package com.monkey.king.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.monkey.king.data.local.database.dao.MonkeyTestDao
import com.monkey.king.data.local.database.dao.TestReportDao
import com.monkey.king.data.local.database.entities.MonkeyTestEntity

@Database(
    entities = [MonkeyTestEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun monkeyTestDao(): MonkeyTestDao
    abstract fun testReportDao(): TestReportDao
}
