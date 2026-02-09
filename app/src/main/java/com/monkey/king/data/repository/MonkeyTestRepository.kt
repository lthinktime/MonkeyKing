package com.monkey.king.data.repository

import com.monkey.king.data.local.database.dao.MonkeyTestDao
import com.monkey.king.data.local.database.dao.TestReportDao
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import com.monkey.king.data.models.TestReport
import com.monkey.king.data.models.TestStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonkeyTestRepository @Inject constructor(
    private val monkeyTestDao: MonkeyTestDao,
    private val testReportDao: TestReportDao
) {

    fun getAllTests(): Flow<List<MonkeyTestEntity>> {
        return monkeyTestDao.getAllTests()
    }

    fun getTestsByPackage(packageName: String): Flow<List<MonkeyTestEntity>> {
        return monkeyTestDao.getTestsByPackage(packageName)
    }

    suspend fun getTestById(testId: Long): MonkeyTestEntity? {
        return monkeyTestDao.getTestById(testId)
    }

    suspend fun saveTest(test: MonkeyTestEntity): Long {
        return monkeyTestDao.insertTest(test)
    }

    suspend fun updateTest(test: MonkeyTestEntity) {
        monkeyTestDao.updateTest(test)
    }

    suspend fun deleteTest(test: MonkeyTestEntity) {
        monkeyTestDao.deleteTest(test)
    }

    suspend fun deleteTestById(testId: Long) {
        monkeyTestDao.deleteTestById(testId)
    }

    fun getTestsByStatus(status: TestStatus): Flow<List<MonkeyTestEntity>> {
        return testReportDao.getTestsByStatus(status)
    }

    suspend fun getStatistics(): TestStatistics {
        return TestStatistics(
            totalTests = testReportDao.getCompletedTestCount(),
            testsWithCrashes = testReportDao.getTestsWithCrashesCount(),
            totalCrashes = testReportDao.getTotalCrashCount(),
            totalAnrs = testReportDao.getTotalAnrCount()
        )
    }
}

data class TestStatistics(
    val totalTests: Int,
    val testsWithCrashes: Int,
    val totalCrashes: Int,
    val totalAnrs: Int
)
