package com.lion8avalon.nfctool.nfc

/** Базова інформація про тег, отримана одразу після виявлення. */
data class TagInfo(
    val uidHex: String,
    val techList: List<String>,
    val atqa: String? = null,
    val sak: String? = null,
    val isNdef: Boolean = false,
    val ndefRecords: List<String> = emptyList(),
    val rawNdefBytes: ByteArray? = null,
    val isMifareClassic: Boolean = false,
    val mifareSectorCount: Int = 0
)

/** Результат читання одного сектора MIFARE Classic. */
data class SectorResult(
    val sectorIndex: Int,
    val keyAFound: ByteArray?,
    val keyBFound: ByteArray?,
    val blocks: List<String> // hex-рядки блоків, якщо вдалось прочитати
)

fun ByteArray.toHex(): String = joinToString("") { "%02X".format(it) }
