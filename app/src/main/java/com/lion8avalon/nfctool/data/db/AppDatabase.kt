package com.lion8avalon.nfctool.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.lion8avalon.nfctool.data.db.dao.LogEntryDao
import com.lion8avalon.nfctool.data.db.dao.ScanRecordDao
import com.lion8avalon.nfctool.data.db.entities.LogEntry
import com.lion8avalon.nfctool.data.db.entities.ScanRecord

@Database(
    entities = [ScanRecord::class, LogEntry::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scanRecordDao(): ScanRecordDao
    abstract fun logEntryDao(): LogEntryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nfc_tool.db"
                ).build().also { INSTANCE = it }
            }
    }
}
