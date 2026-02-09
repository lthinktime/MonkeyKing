package com.monkey.king.util

object Constants {
    // 测试参数默认值
    const val MIN_EVENT_COUNT = 50
    const val MIN_THROTTLE = 100
    const val DEFAULT_EVENT_COUNT = 10000
    const val DEFAULT_THROTTLE = 500

    // 事件比例默认值
    const val DEFAULT_EVENT_TOUCH = 30
    const val DEFAULT_EVENT_MOTION = 20
    const val DEFAULT_EVENT_TRACKBALL = 10
    const val DEFAULT_EVENT_SYSKEYS = 10
    const val DEFAULT_EVENT_APPSWITCH = 15
    const val DEFAULT_EVENT_OTHER = 15

    // 数据库
    const val DATABASE_NAME = "monkeyking_database"
    const val DATABASE_VERSION = 1

    // 通知
    const val NOTIFICATION_CHANNEL_ID = "monkey_test_channel"
    const val NOTIFICATION_CHANNEL_NAME = "Monkey测试"
    const val NOTIFICATION_ID = 1001

    // 文件路径
    const val LOG_DIRECTORY = "MonkeyKingLogs"
}
