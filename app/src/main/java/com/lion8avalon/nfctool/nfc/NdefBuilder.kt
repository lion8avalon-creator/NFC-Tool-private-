package com.lion8avalon.nfctool.nfc

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import java.io.ByteArrayOutputStream

/** Будує NdefMessage для різних типів контенту ("Генератор NDEF-записів"). */
object NdefBuilder {

    fun build(content: WriteContent): NdefMessage = when (content) {
        is WriteContent.PlainText -> NdefMessage(arrayOf(NdefRecord.createTextRecord("uk", content.text)))
        is WriteContent.Url -> NdefMessage(arrayOf(NdefRecord.createUri(content.uri)))
        is WriteContent.Contact -> NdefMessage(arrayOf(buildVCardRecord(content)))
        is WriteContent.WifiCredentials -> NdefMessage(arrayOf(buildWifiRecord(content)))
    }

    private fun buildVCardRecord(c: WriteContent.Contact): NdefRecord {
        val sb = StringBuilder()
        sb.append("BEGIN:VCARD\r\n")
        sb.append("VERSION:3.0\r\n")
        sb.append("FN:${c.name}\r\n")
        c.phone?.takeIf { it.isNotBlank() }?.let { sb.append("TEL:$it\r\n") }
        c.email?.takeIf { it.isNotBlank() }?.let { sb.append("EMAIL:$it\r\n") }
        sb.append("END:VCARD\r\n")
        return NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            "text/vcard".toByteArray(Charsets.US_ASCII),
            ByteArray(0),
            sb.toString().toByteArray(Charsets.UTF_8)
        )
    }

    /**
     * Спрощений Wi-Fi Simple Config (WSC) NDEF-запис — "application/vnd.wfa.wsc".
     * Підтримується не всіма зчитувачами/телефонами, але це стандартний формат
     * для автоматичного підключення до Wi-Fi дотиком NFC.
     */
    private fun buildWifiRecord(c: WriteContent.WifiCredentials): NdefRecord {
        fun tlv(type: Int, value: ByteArray): ByteArray {
            val out = ByteArrayOutputStream()
            out.write((type shr 8) and 0xFF)
            out.write(type and 0xFF)
            out.write((value.size shr 8) and 0xFF)
            out.write(value.size and 0xFF)
            out.write(value)
            return out.toByteArray()
        }

        val ssidBytes = c.ssid.toByteArray(Charsets.UTF_8)
        val keyBytes = c.password.toByteArray(Charsets.UTF_8)
        val encType = if (c.authType == WifiAuthType.OPEN) 0x0001 else 0x0008 // None / AES

        val credential = ByteArrayOutputStream().apply {
            write(tlv(0x1045, ssidBytes)) // SSID
            write(tlv(0x1003, byteArrayOf(((c.authType.code shr 8) and 0xFF).toByte(), (c.authType.code and 0xFF).toByte()))) // Auth Type
            write(tlv(0x100F, byteArrayOf(((encType shr 8) and 0xFF).toByte(), (encType and 0xFF).toByte()))) // Encryption Type
            write(tlv(0x1027, keyBytes)) // Network Key
            write(tlv(0x1020, byteArrayOf(0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte()))) // MAC (broadcast)
        }.toByteArray()

        val payload = ByteArrayOutputStream().apply {
            write(tlv(0x104A, byteArrayOf(0x20))) // Version2
            write(tlv(0x100E, credential)) // Credential
        }.toByteArray()

        return NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            "application/vnd.wfa.wsc".toByteArray(Charsets.US_ASCII),
            ByteArray(0),
            payload
        )
    }
}
