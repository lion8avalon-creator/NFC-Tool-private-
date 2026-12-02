package com.lion8avalon.nfctool.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LogLevel { INFO, SUCCESS, WARNING, ERROR }

/** Технічний запис у журналі операцій (вкладка "Лог"). */
@Entity(tableName = "log_entries")
data class LogEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: LogLevel,
    val operation: String, // READ / WRITE / CLONE / FORMAT / KEY_SEARCH
    val message: String,
    val uidHex: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
