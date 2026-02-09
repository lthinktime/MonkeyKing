package com.monkey.king.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.monkey.king.data.models.ConnectionMode
import com.monkey.king.data.models.TestStatus

@Entity(tableName = "monkey_tests")
data class MonkeyTestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // 应用信息
    val appName: String,
    val packageName: String,

    // 事件配置
    val eventTouch: Int,
    val eventMotion: Int,
    val eventTrackball: Int,
    val eventNav: Int,
    val eventMajorNav: Int,
    val eventSysKeys: Int,
    val eventAppSwitch: Int,
    val eventOther: Int,

    // 测试参数
    val eventCount: Int,
    val throttle: Int,
    val seed: Long?,

    // 高级选项
    val ignoreCrashes: Boolean,
    val ignoreTimeouts: Boolean,
    val ignoreSecurityExceptions: Boolean,
    val monitorNativeCrashes: Boolean,
    val killProcessAfterError: Boolean,

    // 测试结果
    val startTime: Long,
    val endTime: Long?,
    val crashCount: Int,
    val anrCount: Int,
    val status: TestStatus,

    // 日志路径
    val logPath: String,

    // 设备信息
    val deviceModel: String,
    val androidVersion: String,
    val connectionMode: ConnectionMode
)
