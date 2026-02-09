package com.monkey.king.data.local.database.dao

import androidx.room.*
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import com.monkey.king.data.models.TestStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface TestReportDao {

    @Query("SELECT * FROM monkey_tests WHERE status = :status ORDER BY startTime DESC")
    fun getTestsByStatus(status: TestStatus): Flow<List<MonkeyTestEntity>>

    @Query("SELECT COUNT(*) FROM monkey_tests WHERE status = 'COMPLETED'")
    suspend fun getCompletedTestCount(): Int

    @Query("SELECT COUNT(*) FROM monkey_tests WHERE crashCount > 0")
    suspend fun getTestsWithCrashesCount(): Int

    @Query("SELECT SUM(crashCount) FROM monkey_tests")
    suspend fun getTotalCrashCount(): Int

    @Query("SELECT SUM(anrCount) FROM monkey_tests")
    suspend fun getTotalAnrCount(): Int
}
