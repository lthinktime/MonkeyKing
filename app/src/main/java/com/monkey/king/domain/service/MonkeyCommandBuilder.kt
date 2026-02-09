package com.monkey.king.domain.service

import com.monkey.king.data.models.MonkeyConfig
import javax.inject.Inject

class MonkeyCommandBuilder @Inject constructor() {

    fun buildCommand(config: MonkeyConfig): String {
        val parts = mutableListOf<String>()

        // 基础命令
        parts.add("monkey")

        // 事件比例配置（每个参数单独添加）
        if (config.eventTouch > 0) {
            parts.add("--pct-touch")
            parts.add("${config.eventTouch}")
        }
        if (config.eventMotion > 0) {
            parts.add("--pct-motion")
            parts.add("${config.eventMotion}")
        }
        if (config.eventTrackball > 0) {
            parts.add("--pct-trackball")
            parts.add("${config.eventTrackball}")
        }
        if (config.eventNav > 0) {
            parts.add("--pct-nav")
            parts.add("${config.eventNav}")
        }
        if (config.eventMajorNav > 0) {
            parts.add("--pct-majornav")
            parts.add("${config.eventMajorNav}")
        }
        if (config.eventSysKeys > 0) {
            parts.add("--pct-syskeys")
            parts.add("${config.eventSysKeys}")
        }
        if (config.eventAppSwitch > 0) {
            parts.add("--pct-appswitch")
            parts.add("${config.eventAppSwitch}")
        }
        if (config.eventOther > 0) {
            parts.add("--pct-anyevent")
            parts.add("${config.eventOther}")
        }

        // 高级选项
        if (config.ignoreCrashes) {
            parts.add("--ignore-crashes")
        }
        if (config.ignoreTimeouts) {
            parts.add("--ignore-timeouts")
        }
        if (config.ignoreSecurityExceptions) {
            parts.add("--ignore-security-exceptions")
        }
        if (config.monitorNativeCrashes) {
            parts.add("--monitor-native-crashes")
        }
        if (config.killProcessAfterError) {
            parts.add("--kill-process-after-error")
        }

        // 随机种子
        config.seed?.let {
            parts.add("-s")
            parts.add("$it")
        }

        // 包名
        parts.add("-p")
        parts.add(config.packageName)

        // 延迟
        parts.add("--throttle")
        parts.add("${config.throttle}")

        // 详细日志
        parts.add("-v")
        parts.add("-v")
        parts.add("-v")

        // 事件总数（最后一个参数）
        parts.add("${config.eventCount}")

        // 用空格连接所有参数
        return parts.joinToString(" ")
    }
}
