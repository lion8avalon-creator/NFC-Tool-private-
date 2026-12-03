package com.lion8avalon.nfctool.nfc.ultralight

/** Стандартні розміри пам'яті NTAG21x (сторінки по 4 байти, фіксовані зміщення конфігурації). */
enum class NtagChipType(val label: String, val totalPages: Int) {
    NTAG213("NTAG213", 45),
    NTAG215("NTAG215", 135),
    NTAG216("NTAG216", 231);

    val cfg1Page: Int get() = totalPages - 3
    val pwdPage: Int get() = totalPages - 2
    val packPage: Int get() = totalPages - 1
}
