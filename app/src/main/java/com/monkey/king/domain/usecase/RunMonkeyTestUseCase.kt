package com.monkey.king.domain.usecase

import android.content.Context
import android.os.Build
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import com.monkey.king.data.models.*
import com.monkey.king.data.repository.AdbRepository
import com.monkey.king.data.repository.MonkeyTestRepository
import com.monkey.king.di.IoDispatcher
import com.monkey.king.domain.service.MonkeyCancelManager
import com.monkey.king.domain.service.MonkeyCommandBuilder
import com.monkey.king.domain.service.MonkeyTestService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class RunMonkeyTestUseCase @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val adbRepository: AdbRepository,
    private val testRepository: MonkeyTestRepository,
    private val commandBuilder: MonkeyCommandBuilder,
    private val cancelManager: MonkeyCancelManager,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) {

    operator fun invoke(config: MonkeyConfig): Flow<TestState> = flow {
        emit(TestState.Preparing)

        // 构建命令
        val command = commandBuilder.buildCommand(config)
        emit(TestState.CommandGenerated(command))

        // 保存测试记录到数据库
        val deviceInfo = adbRepository.getDeviceInfo()
        val testEntity = MonkeyTestEntity(
            appName = config.appName,
            packageName = config.packageName,
            eventTouch = config.eventTouch,
            eventMotion = config.eventMotion,
            eventTrackball = config.eventTrackball,
            eventNav = config.eventNav,
            eventMajorNav = config.eventMajorNav,
            eventSysKeys = config.eventSysKeys,
            eventAppSwitch = config.eventAppSwitch,
            eventOther = config.eventOther,
            eventCount = config.eventCount,
            throttle = config.throttle,
            seed = config.seed,
            ignoreCrashes = config.ignoreCrashes,
            ignoreTimeouts = config.ignoreTimeouts,
            ignoreSecurityExceptions = config.ignoreSecurityExceptions,
            monitorNativeCrashes = config.monitorNativeCrashes,
            killProcessAfterError = config.killProcessAfterError,
            startTime = System.currentTimeMillis(),
            endTime = null,
            crashCount = 0,
            anrCount = 0,
            status = TestStatus.RUNNING,
            logPath = "",
            deviceModel = deviceInfo.model,
            androidVersion = deviceInfo.androidVersion,
            connectionMode = config.connectionMode
        )

        val testId = testRepository.saveTest(testEntity)

        // 模拟执行测试（实际应该调用 adb shell monkey ...）
        emit(TestState.Running(progress = 0f))

        try {
            cancelManager.onTestStart(config.connectionMode)
            MonkeyTestService.start(appContext)
            // 执行 monkey 命令（直接在设备上执行，不使用adb）
            val result = adbRepository.executeShellCommand(command, config.connectionMode)

            result.onSuccess { output ->
                // 解析结果
                val report = parseMonkeyOutput(output, config, deviceInfo)

                // 更新数据库
                testRepository.updateTest(
                    testEntity.copy(
                        id = testId,
                        endTime = System.currentTimeMillis(),
                        crashCount = report.crashCount,
                        anrCount = report.anrCount,
                        status = report.status,
                        logPath = output
                    )
                )

                emit(TestState.Completed(report))
            }.onFailure { error ->
                // 更新为失败状态
                testRepository.updateTest(
                    testEntity.copy(
                        id = testId,
                        endTime = System.currentTimeMillis(),
                        status = TestStatus.FAILED
                    )
                )
                emit(TestState.Failed(error.message ?: "Unknown error"))
            }
        } catch (e: Exception) {
            testRepository.updateTest(
                testEntity.copy(
                    id = testId,
                    endTime = System.currentTimeMillis(),
                    status = TestStatus.FAILED
                )
            )
            emit(TestState.Failed(e.message ?: "Unknown error"))
        } finally {
            cancelManager.onTestEnd()
            MonkeyTestService.stop(appContext)
        }
    }.flowOn(ioDispatcher)

    private fun parseMonkeyOutput(
        output: String,
        config: MonkeyConfig,
        deviceInfo: com.monkey.king.data.repository.DeviceInfo
    ): TestReport {
        val crashCount = output.split("CRASH:").size - 1
        val anrCount = output.split("ANR in").size - 1

        val status = when {
            crashCount > 0 || anrCount > 0 -> TestStatus.FAILED
            output.contains("Monkey finished") -> TestStatus.COMPLETED
            else -> TestStatus.FAILED
        }

        return TestReport(
            appName = config.appName,
            packageName = config.packageName,
            startTime = config.startTime,
            endTime = System.currentTimeMillis(),
            eventCount = config.eventCount,
            crashCount = crashCount,
            anrCount = anrCount,
            rawLog = output,
            status = status,
            deviceModel = deviceInfo.model,
            androidVersion = deviceInfo.androidVersion,
            connectionMode = config.connectionMode
        )
    }
}
