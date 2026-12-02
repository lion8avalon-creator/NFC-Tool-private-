package com.lion8avalon.nfctool.data.repository

import com.lion8avalon.nfctool.data.db.AppDatabase
import com.lion8avalon.nfctool.data.db.entities.LogEntry
import com.lion8avalon.nfctool.data.db.entities.LogLevel
import com.lion8avalon.nfctool.data.db.entities.ScanRecord
import com.lion8avalon.nfctool.nfc.SectorResult
import com.lion8avalon.nfctool.nfc.TagInfo
import com.lion8avalon.nfctool.nfc.toHex
import kotlinx.coroutines.flow.Flow

class NfcRepository(private val db: AppDatabase) {

    fun observeScans(): Flow<List<ScanRecord>> = db.scanRecordDao().observeAll()
    fun observeLog(): Flow<List<LogEntry>> = db.logEntryDao().observeRecent()
    fun search(query: String): Flow<List<ScanRecord>> = db.scanRecordDao().search(query)

    suspend fun saveScan(info: TagInfo, sectors: List<SectorResult>? = null, label: String? = null): Long {
        val dumpJson = sectors?.let { sectorsToJson(it) }
        return db.scanRecordDao().insert(
            ScanRecord(
                uidHex = info.uidHex,
                label = label,
                techList = info.techList.joinToString(","),
                isNdef = info.isNdef,
                isMifareClassic = info.isMifareClassic,
                mifareSectorCount = info.mifareSectorCount,
                dumpJson = dumpJson
            )
        )
    }

    suspend fun log(level: LogLevel, operation: String, message: String, uidHex: String? = null) {
        db.logEntryDao().insert(LogEntry(level = level, operation = operation, message = message, uidHex = uidHex))
    }

    private fun sectorsToJson(sectors: List<SectorResult>): String {
        val sb = StringBuilder("[")
        sectors.forEachIndexed { i, s ->
            if (i > 0) sb.append(",")
            sb.append("{\"sector\":${s.sectorIndex},")
            sb.append("\"keyA\":${s.keyAFound?.toHex()?.let { "\"$it\"" } ?: "null"},")
            sb.append("\"keyB\":${s.keyBFound?.toHex()?.let { "\"$it\"" } ?: "null"},")
            sb.append("\"blocks\":[${s.blocks.joinToString(",") { "\"$it\"" }}]}")
        }
        sb.append("]")
        return sb.toString()
    }
}
