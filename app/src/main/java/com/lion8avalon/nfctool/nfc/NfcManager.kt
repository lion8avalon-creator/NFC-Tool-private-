package com.lion8avalon.nfctool.nfc

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NdefMessage
import android.nfc.NdefRecord
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.MifareClassic
import android.nfc.tech.Ndef
import com.lion8avalon.nfctool.nfc.mifare.MifareClassicReader

/**
 * Обгортка над NfcAdapter: foreground dispatch (щоб тег ловив саме відкритий екран,
 * а не системний обробник), парсинг тега в [TagInfo], NDEF read/write.
 */
class NfcManager(private val activity: Activity) {

    private val adapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)

    val isNfcAvailable: Boolean get() = adapter != null
    val isNfcEnabled: Boolean get() = adapter?.isEnabled == true

    fun enableForegroundDispatch() {
        val adapter = adapter ?: return
        val intent = Intent(activity, activity.javaClass).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            activity, 0, intent,
            PendingIntent.FLAG_MUTABLE
        )
        val filters = arrayOf(
            IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED),
            IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED),
            IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)
        )
        adapter.enableForegroundDispatch(activity, pendingIntent, filters, null)
    }

    fun disableForegroundDispatch() {
        adapter?.disableForegroundDispatch(activity)
    }

    /** Базовий розбір тега без важких операцій (швидко, для логу/прев'ю). */
    fun readBasicInfo(tag: Tag): TagInfo {
        val uid = tag.id.toHex()
        val techList = tag.techList.map { it.substringAfterLast('.') }

        var ndefRecordsText = emptyList<String>()
        var isNdef = false
        try {
            Ndef.get(tag)?.let { ndef ->
                isNdef = true
                val message = ndef.cachedNdefMessage ?: ndef.ndefMessage
                ndefRecordsText = message?.records?.map { decodeNdefRecord(it) } ?: emptyList()
            }
        } catch (_: Exception) {
        }

        var isMifare = false
        var sectorCount = 0
        try {
            MifareClassic.get(tag)?.let {
                isMifare = true
                sectorCount = it.sectorCount
            }
        } catch (_: Exception) {
        }

        return TagInfo(
            uidHex = uid,
            techList = techList,
            isNdef = isNdef,
            ndefRecords = ndefRecordsText,
            isMifareClassic = isMifare,
            mifareSectorCount = sectorCount
        )
    }

    /** Повне читання MIFARE Classic (блокуюче — викликати поза головним потоком). */
    fun readMifareClassicFull(tag: Tag): Pair<List<SectorResult>, Boolean>? {
        val mifare = MifareClassic.get(tag) ?: return null
        return MifareClassicReader.readAll(mifare)
    }

    /** Запис простого текстового NDEF-повідомлення на тег. */
    fun writeNdefText(tag: Tag, text: String): Boolean {
        val ndef = Ndef.get(tag) ?: return false
        return try {
            val record = NdefRecord.createTextRecord("uk", text)
            val message = NdefMessage(arrayOf(record))
            ndef.connect()
            if (!ndef.isWritable) return false
            if (message.toByteArray().size > ndef.maxSize) return false
            ndef.writeNdefMessage(message)
            true
        } catch (e: Exception) {
            false
        } finally {
            try { ndef.close() } catch (_: Exception) {}
        }
    }

    /** Запис URL як NDEF. */
    fun writeNdefUri(tag: Tag, uri: String): Boolean {
        val ndef = Ndef.get(tag) ?: return false
        return try {
            val record = NdefRecord.createUri(uri)
            val message = NdefMessage(arrayOf(record))
            ndef.connect()
            if (!ndef.isWritable) return false
            if (message.toByteArray().size > ndef.maxSize) return false
            ndef.writeNdefMessage(message)
            true
        } catch (e: Exception) {
            false
        } finally {
            try { ndef.close() } catch (_: Exception) {}
        }
    }

    private fun decodeNdefRecord(record: NdefRecord): String {
        return try {
            when {
                record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_TEXT) -> {
                    val payload = record.payload
                    val languageCodeLength = payload[0].toInt() and 0x3F
                    String(payload, languageCodeLength + 1, payload.size - languageCodeLength - 1, Charsets.UTF_8)
                }
                record.tnf == NdefRecord.TNF_WELL_KNOWN && record.type.contentEquals(NdefRecord.RTD_URI) -> {
                    record.toUri()?.toString() ?: "(uri)"
                }
                else -> record.toUri()?.toString() ?: String(record.payload, Charsets.UTF_8)
            }
        } catch (e: Exception) {
            "(не вдалось декодувати запис)"
        }
    }

    companion object {
        fun tagFromIntent(intent: Intent): Tag? {
            @Suppress("DEPRECATION")
            return intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        }
    }
}
