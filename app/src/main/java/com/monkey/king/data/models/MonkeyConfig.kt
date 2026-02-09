package com.monkey.king.data.models

data class MonkeyConfig(
    // 应用信息
    val packageName: String = "",
    val appName: String = "",
    val appIconPath: String = "",

    // 事件配置 (百分比，总和必须为100)
    val eventTouch: Int = 30,
    val eventMotion: Int = 20,
    val eventTrackball: Int = 10,
    val eventNav: Int = 0,
    val eventMajorNav: Int = 0,
    val eventSysKeys: Int = 10,
    val eventAppSwitch: Int = 15,
    val eventOther: Int = 15,

    // 测试参数
    val eventCount: Int = 10000,
    val throttle: Int = 500,
    val seed: Long? = null,
    val runTimeMinutes: Int? = null,

    // 高级选项
    val ignoreCrashes: Boolean = true,
    val ignoreTimeouts: Boolean = true,
    val ignoreSecurityExceptions: Boolean = true,
    val monitorNativeCrashes: Boolean = false,
    val killProcessAfterError: Boolean = false,

    // 连接模式
    val connectionMode: ConnectionMode = ConnectionMode.WIRELESS,

    // 其他
    val startTime: Long = System.currentTimeMillis()
) {
    val eventTotal: Int
        get() = eventTouch + eventMotion + eventTrackball +
                eventNav + eventMajorNav + eventSysKeys +
                eventAppSwitch + eventOther

    val isValid: Boolean
        get() = packageName.isNotEmpty() && eventTotal == 100 &&
                eventCount >= 50 && throttle >= 100
}

enum class ConnectionMode {
    WIRELESS,
    USB
}
