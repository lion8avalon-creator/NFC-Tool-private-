package com.lion8avalon.nfctool.data.db

import androidx.room.TypeConverter
import com.lion8avalon.nfctool.data.db.entities.LogLevel

class Converters {
    @TypeConverter
    fun fromLogLevel(level: LogLevel): String = level.name

    @TypeConverter
    fun toLogLevel(value: String): LogLevel = LogLevel.valueOf(value)
}
