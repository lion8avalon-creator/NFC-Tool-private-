package com.lion8avalon.nfctool.nfc

/** Що саме записати на мітку — результат форми в "Генераторі NDEF-записів". */
sealed class WriteContent {
    data class PlainText(val text: String) : WriteContent()
    data class Url(val uri: String) : WriteContent()
    data class WifiCredentials(
        val ssid: String,
        val password: String,
        val authType: WifiAuthType = WifiAuthType.WPA2
    ) : WriteContent()
    data class Contact(val name: String, val phone: String?, val email: String?) : WriteContent()
}

enum class WifiAuthType(val code: Int, val label: String) {
    OPEN(0x0001, "Відкрита"),
    WPA_PERSONAL(0x0002, "WPA"),
    WPA2(0x0020, "WPA2")
}
