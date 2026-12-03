package com.lion8avalon.nfctool.ui

import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.TagInfo

/** Поточний режим очікування/обробки тега на головному екрані. */
enum class ScanMode { NONE, READING, WRITING }

/** Стан NFC-адаптера телефону — показуємо банер, якщо недоступний чи вимкнутий. */
data class NfcStatus(val available: Boolean = true, val enabled: Boolean = true)

/** Стан після завершення операції з тегом — для показу користувачу й запису в лог/базу. */
data class LastOperationResult(
    val success: Boolean,
    val tagInfo: TagInfo? = null,
    val sectors: List<SectorResult>? = null,
    val ultralightPages: List<String>? = null,
    val message: String
)

data class NfcUiState(
    val mode: ScanMode = ScanMode.NONE,
    val operationLabel: String? = null,
    val lastResult: LastOperationResult? = null,
    val repeatEnabled: Boolean = false,
    val totalScanned: Int = 0,
    val totalWritten: Int = 0,
    val totalInDb: Int = 0
)
