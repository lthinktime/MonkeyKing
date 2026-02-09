package com.monkey.king.data.models

data class TestReport(
    val id: Long = 0,
    val appName: String,
    val packageName: String,
    val startTime: Long,
    val endTime: Long,
    val eventCount: Int,
    val crashCount: Int,
    val anrCount: Int,
    val rawLog: String,
    val status: TestStatus,
    val deviceModel: String,
    val androidVersion: String,
    val connectionMode: ConnectionMode
) {
    val duration: Long
        get() = endTime - startTime

    val isSuccessful: Boolean
        get() = status == TestStatus.COMPLETED && crashCount == 0 && anrCount == 0
}

enum class TestStatus {
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}

sealed class TestState {
    object Idle : TestState()
    object Preparing : TestState()
    data class CommandGenerated(val command: String) : TestState()
    data class Running(val progress: Float = 0f) : TestState()
    data class Completed(val report: TestReport) : TestState()
    data class Failed(val error: String) : TestState()
}
