package com.monkey.king.data.local.database

import androidx.room.TypeConverter
import com.monkey.king.data.models.ConnectionMode
import com.monkey.king.data.models.TestStatus

class Converters {

    @TypeConverter
    fun fromTestStatus(value: TestStatus): String {
        return value.name
    }

    @TypeConverter
    fun toTestStatus(value: String): TestStatus {
        return TestStatus.valueOf(value)
    }

    @TypeConverter
    fun fromConnectionMode(value: ConnectionMode): String {
        return value.name
    }

    @TypeConverter
    fun toConnectionMode(value: String): ConnectionMode {
        return ConnectionMode.valueOf(value)
    }
}
