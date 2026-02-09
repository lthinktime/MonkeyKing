package com.monkey.king.di

import android.content.Context
import androidx.room.Room
import com.monkey.king.data.local.database.AppDatabase
import com.monkey.king.data.local.database.dao.MonkeyTestDao
import com.monkey.king.data.local.database.dao.TestReportDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "monkeyking_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideMonkeyTestDao(database: AppDatabase): MonkeyTestDao {
        return database.monkeyTestDao()
    }

    @Provides
    fun provideTestReportDao(database: AppDatabase): TestReportDao {
        return database.testReportDao()
    }
}
