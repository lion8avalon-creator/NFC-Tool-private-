package com.lion8avalon.nfctool.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Один запис про скановану мітку/картку — для вкладки "База". */
@Entity(tableName = "scan_records")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val uidHex: String,
    val label: String? = null, // користувацька назва/нотатка
    val techList: String, // через кому
    val isNdef: Boolean,
    val isMifareClassic: Boolean,
    val mifareSectorCount: Int,
    val dumpJson: String? = null, // повний дамп (сектори/блоки) у JSON, якщо прочитано
    val createdAt: Long = System.currentTimeMillis()
)
