package com.monkey.king.data.local.database.dao

import androidx.room.*
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MonkeyTestDao {

    @Query("SELECT * FROM monkey_tests ORDER BY startTime DESC")
    fun getAllTests(): Flow<List<MonkeyTestEntity>>

    @Query("SELECT * FROM monkey_tests WHERE id = :testId")
    suspend fun getTestById(testId: Long): MonkeyTestEntity?

    @Query("SELECT * FROM monkey_tests WHERE packageName = :packageName ORDER BY startTime DESC")
    fun getTestsByPackage(packageName: String): Flow<List<MonkeyTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: MonkeyTestEntity): Long

    @Update
    suspend fun updateTest(test: MonkeyTestEntity)

    @Delete
    suspend fun deleteTest(test: MonkeyTestEntity)

    @Query("DELETE FROM monkey_tests WHERE id = :testId")
    suspend fun deleteTestById(testId: Long)

    @Query("DELETE FROM monkey_tests")
    suspend fun deleteAllTests()
}
