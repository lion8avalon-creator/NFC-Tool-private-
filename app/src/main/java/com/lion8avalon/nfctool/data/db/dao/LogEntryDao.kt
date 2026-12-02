package com.lion8avalon.nfctool.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.lion8avalon.nfctool.data.db.entities.LogEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface LogEntryDao {
    @Query("SELECT * FROM log_entries ORDER BY timestamp DESC LIMIT 500")
    fun observeRecent(): Flow<List<LogEntry>>

    @Insert
    suspend fun insert(entry: LogEntry): Long

    @Query("DELETE FROM log_entries")
    suspend fun clear()
}
