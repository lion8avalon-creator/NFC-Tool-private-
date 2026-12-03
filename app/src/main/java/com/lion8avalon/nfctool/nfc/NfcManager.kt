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
import android.nfc.tech.MifareUltralight
import android.nfc.tech.Ndef
import android.nfc.tech.NdefFormatable
import android.nfc.tech.NfcA
import com.lion8avalon.nfctool.nfc.mifare.MifareClassicReader
import com.lion8avalon.nfctool.nfc.mifare.MifareClassicWriter
import com.lion8avalon.nfctool.nfc.mifare.WriteSummary
import com.lion8avalon.nfctool.nfc.ultralight.NtagChipType
import com.lion8avalon.nfctool.nfc.ultralight.PasswordOpResult
import com.lion8avalon.nfctool.nfc.ultralight.UltralightTool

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

        var atqa: String? = null
        var sak: String? = null
        try {
            NfcA.get(tag)?.let { nfcA ->
                atqa = nfcA.atqa.toHex()
                sak = "%02X".format(nfcA.sak.toInt() and 0xFF)
            }
        } catch (_: Exception) {
        }

        var ndefRecordsText = emptyList<String>()
        var rawNdef: ByteArray? = null
        var isNdef = false
        try {
            Ndef.get(tag)?.let { ndef ->
                isNdef = true
                val message = ndef.cachedNdefMessage ?: ndef.ndefMessage
                ndefRecordsText = message?.records?.map { decodeNdefRecord(it) } ?: emptyList()
                rawNdef = message?.toByteArray()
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
            atqa = atqa,
            sak = sak,
            isNdef = isNdef,
            ndefRecords = ndefRecordsText,
            rawNdefBytes = rawNdef,
            isMifareClassic = isMifare,
            mifareSectorCount = sectorCount
        )
    }

    /** Повне читання MIFARE Classic (блокуюче — викликати поза головним потоком). */
    fun readMifareClassicFull(tag: Tag): Pair<List<SectorResult>, Boolean>? {
        val mifare = MifareClassic.get(tag) ?: return null
        return MifareClassicReader.readAll(mifare)
    }

    /** Запис довільного NDEF-повідомлення ("Генератор NDEF-записів", клонування NDEF-тегів). */
    fun writeNdefMessage(tag: Tag, message: NdefMessage): Boolean {
        val existing = Ndef.get(tag)
        if (existing != null) {
            return try {
                existing.connect()
                if (!existing.isWritable) return false
                if (message.toByteArray().size > existing.maxSize) return false
                existing.writeNdefMessage(message)
                true
            } catch (e: Exception) {
                false
            } finally {
                try { existing.close() } catch (_: Exception) {}
            }
        }
        // Тег ще не відформатований під NDEF — пробуємо NdefFormatable.
        val formatable = NdefFormatable.get(tag) ?: return false
        return try {
            formatable.connect()
            formatable.format(message)
            true
        } catch (e: Exception) {
            false
        } finally {
            try { formatable.close() } catch (_: Exception) {}
        }
    }

    /** Запис контенту, зібраного "Генератором NDEF-записів". */
    fun writeContent(tag: Tag, content: WriteContent): Boolean =
        writeNdefMessage(tag, NdefBuilder.build(content))

    /** Стирання NDEF-вмісту мітки (безпечне форматування: порожнє повідомлення). */
    fun formatNdef(tag: Tag): Boolean {
        val ndef = Ndef.get(tag)
        return try {
            if (ndef != null) {
                ndef.connect()
                if (!ndef.isWritable) return false
                ndef.writeNdefMessage(NdefMessage(arrayOf(NdefRecord(NdefRecord.TNF_EMPTY, ByteArray(0), ByteArray(0), ByteArray(0)))))
                true
            } else {
                val formatable = NdefFormatable.get(tag) ?: return false
                formatable.connect()
                formatable.format(null)
                formatable.close()
                true
            }
        } catch (e: Exception) {
            false
        } finally {
            try { ndef?.close() } catch (_: Exception) {}
        }
    }

    /** Фабричне форматування MIFARE Classic — лише для секторів з уже відомим ключем. */
    fun formatMifareFactory(tag: Tag, sectors: List<SectorResult>): WriteSummary? {
        val mifare = MifareClassic.get(tag) ?: return null
        return MifareClassicWriter.formatFactory(mifare, sectors)
    }

    /** Записує раніше прочитаний дамп (з редактора/клонування) на тег того ж типу. */
    fun writeMifareDump(tag: Tag, sectors: List<SectorResult>): WriteSummary? {
        val mifare = MifareClassic.get(tag) ?: return null
        return MifareClassicWriter.writeDump(mifare, sectors)
    }

    /** Блокує NDEF-мітку назавжди в режим "лише читання" (НЕЗВОРОТНО). */
    fun lockNdef(tag: Tag): Boolean {
        val ndef = Ndef.get(tag) ?: return false
        return try {
            ndef.connect()
            if (!ndef.canMakeReadOnly()) return false
            ndef.makeReadOnly()
        } catch (e: Exception) {
            false
        } finally {
            try { ndef.close() } catch (_: Exception) {}
        }
    }

    /** Повне читання пам'яті MIFARE Ultralight / NTAG (всі сторінки по 4 байти). */
    fun readUltralightFull(tag: Tag): List<String>? {
        val ultralight = MifareUltralight.get(tag) ?: return null
        return UltralightTool.readAll(ultralight)
    }

    fun setUltralightPassword(tag: Tag, chip: NtagChipType, password: ByteArray): PasswordOpResult {
        val ultralight = MifareUltralight.get(tag)
            ?: return PasswordOpResult(false, "Це не MIFARE Ultralight/NTAG")
        return UltralightTool.setPassword(ultralight, chip, password)
    }

    fun removeUltralightPassword(tag: Tag, chip: NtagChipType, currentPassword: ByteArray): PasswordOpResult {
        val ultralight = MifareUltralight.get(tag)
            ?: return PasswordOpResult(false, "Це не MIFARE Ultralight/NTAG")
        return UltralightTool.removePassword(ultralight, chip, currentPassword)
    }

    /** Надсилає довільну hex-команду тегу (ISO14443-3A transceive) — "Розширені команди NFC". */
    fun sendRawCommand(tag: Tag, commandHex: String): String? {
        val nfcA = NfcA.get(tag) ?: return null
        return try {
            nfcA.connect()
            val command = hexToBytes(commandHex)
            val response = nfcA.transceive(command)
            response.toHex()
        } catch (e: Exception) {
            null
        } finally {
            try { nfcA.close() } catch (_: Exception) {}
        }
    }

    private fun hexToBytes(hex: String): ByteArray {
        val clean = hex.filter { it.isDigit() || it.uppercaseChar() in 'A'..'F' }
        return ByteArray(clean.length / 2) { i ->
            ((Character.digit(clean[i * 2], 16) shl 4) + Character.digit(clean[i * 2 + 1], 16)).toByte()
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
