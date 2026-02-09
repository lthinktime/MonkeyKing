package com.monkey.king.presentation.screens.test

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.monkey.king.data.models.*
import com.monkey.king.domain.usecase.RunMonkeyTestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TestConfigViewModel @Inject constructor(
    private val runMonkeyTestUseCase: RunMonkeyTestUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TestConfigUiState())
    val uiState: StateFlow<TestConfigUiState> = _uiState.asStateFlow()

    private val _testState = MutableStateFlow<TestState>(TestState.Idle)
    val testState: StateFlow<TestState> = _testState.asStateFlow()

    fun updateSelectedApp(app: InstalledApp) {
        _uiState.update { it.copy(selectedApp = app) }
    }

    fun updateEventPercentage(eventType: EventType, value: Float) {
        val newValue = value.toInt().coerceIn(0, 100)
        _uiState.update { currentState ->
            val newState = when (eventType) {
                EventType.TOUCH -> currentState.copy(eventTouch = newValue)
                EventType.MOTION -> currentState.copy(eventMotion = newValue)
                EventType.TRACKBALL -> currentState.copy(eventTrackball = newValue)
                EventType.NAV -> currentState.copy(eventNav = newValue)
                EventType.MAJOR_NAV -> currentState.copy(eventMajorNav = newValue)
                EventType.SYSKEYS -> currentState.copy(eventSysKeys = newValue)
                EventType.APPSWITCH -> currentState.copy(eventAppSwitch = newValue)
                EventType.OTHER -> currentState.copy(eventOther = newValue)
            }

            // 自动调整其他事件以保持总和为100
            autoAdjustEvents(newState, eventType)
        }
    }

    private fun autoAdjustEvents(state: TestConfigUiState, changedType: EventType): TestConfigUiState {
        val total = state.eventTotal
        if (total == 100) return state

        // 简单策略：如果超过100，从其他事件中减少；如果不足100，暂不调整
        if (total > 100) {
            val excess = total - 100
            // 从最大的其他事件中减少
            val events = listOf(
                EventType.TOUCH to state.eventTouch,
                EventType.MOTION to state.eventMotion,
                EventType.TRACKBALL to state.eventTrackball,
                EventType.NAV to state.eventNav,
                EventType.MAJOR_NAV to state.eventMajorNav,
                EventType.SYSKEYS to state.eventSysKeys,
                EventType.APPSWITCH to state.eventAppSwitch,
                EventType.OTHER to state.eventOther
            ).filter { it.first != changedType && it.second > 0 }
                .sortedByDescending { it.second }

            var remaining = excess
            var newState = state
            for ((type, value) in events) {
                if (remaining <= 0) break
                val reduce = minOf(remaining, value)
                newState = when (type) {
                    EventType.TOUCH -> newState.copy(eventTouch = value - reduce)
                    EventType.MOTION -> newState.copy(eventMotion = value - reduce)
                    EventType.TRACKBALL -> newState.copy(eventTrackball = value - reduce)
                    EventType.NAV -> newState.copy(eventNav = value - reduce)
                    EventType.MAJOR_NAV -> newState.copy(eventMajorNav = value - reduce)
                    EventType.SYSKEYS -> newState.copy(eventSysKeys = value - reduce)
                    EventType.APPSWITCH -> newState.copy(eventAppSwitch = value - reduce)
                    EventType.OTHER -> newState.copy(eventOther = value - reduce)
                }
                remaining -= reduce
            }
            return newState
        }

        return state
    }

    fun updateEventCount(count: Int) {
        _uiState.update { it.copy(eventCount = count.coerceAtLeast(50)) }
    }

    fun updateThrottle(throttle: Int) {
        _uiState.update { it.copy(throttle = throttle.coerceAtLeast(100)) }
    }

    fun updateSeed(seed: String) {
        _uiState.update { it.copy(seed = seed.toLongOrNull()) }
    }

    fun updateRunTimeMinutes(minutes: Int) {
        _uiState.update { it.copy(runTimeMinutes = minutes.coerceAtLeast(1)) }
    }

    fun updateUseRunTime(useRunTime: Boolean) {
        _uiState.update { it.copy(useRunTime = useRunTime) }
    }

    fun toggleAdvancedOption(option: AdvancedOption) {
        _uiState.update { state ->
            when (option) {
                AdvancedOption.IGNORE_CRASHES -> state.copy(ignoreCrashes = !state.ignoreCrashes)
                AdvancedOption.IGNORE_TIMEOUTS -> state.copy(ignoreTimeouts = !state.ignoreTimeouts)
                AdvancedOption.IGNORE_SECURITY -> state.copy(ignoreSecurityExceptions = !state.ignoreSecurityExceptions)
                AdvancedOption.MONITOR_NATIVE -> state.copy(monitorNativeCrashes = !state.monitorNativeCrashes)
                AdvancedOption.KILL_ON_ERROR -> state.copy(killProcessAfterError = !state.killProcessAfterError)
            }
        }
    }

    fun updateConnectionMode(mode: ConnectionMode) {
        _uiState.update { it.copy(connectionMode = mode) }
    }

    fun startTest() {
        val state = _uiState.value
        val selectedApp = state.selectedApp ?: return

        // 如果使用运行时间，计算事件总数
        val eventCount = if (state.useRunTime && state.runTimeMinutes != null) {
            // events = (时间(分钟) * 60 * 1000 / throttle(ms))
            ((state.runTimeMinutes * 60 * 1000) / state.throttle)
        } else {
            state.eventCount
        }

        val config = MonkeyConfig(
            packageName = selectedApp.packageName,
            appName = selectedApp.appName,
            appIconPath = "",
            eventTouch = state.eventTouch,
            eventMotion = state.eventMotion,
            eventTrackball = state.eventTrackball,
            eventNav = state.eventNav,
            eventMajorNav = state.eventMajorNav,
            eventSysKeys = state.eventSysKeys,
            eventAppSwitch = state.eventAppSwitch,
            eventOther = state.eventOther,
            eventCount = eventCount,
            throttle = state.throttle,
            seed = state.seed,
            runTimeMinutes = state.runTimeMinutes,
            ignoreCrashes = state.ignoreCrashes,
            ignoreTimeouts = state.ignoreTimeouts,
            ignoreSecurityExceptions = state.ignoreSecurityExceptions,
            monitorNativeCrashes = state.monitorNativeCrashes,
            killProcessAfterError = state.killProcessAfterError,
            connectionMode = state.connectionMode
        )

        viewModelScope.launch {
            runMonkeyTestUseCase(config).collect { state ->
                _testState.value = state
            }
        }
    }

    fun resetTestState() {
        _testState.value = TestState.Idle
    }

}

data class TestConfigUiState(
    val selectedApp: InstalledApp? = null,

    // 事件配置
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
    val useRunTime: Boolean = false,

    // 高级选项
    val ignoreCrashes: Boolean = true,
    val ignoreTimeouts: Boolean = true,
    val ignoreSecurityExceptions: Boolean = true,
    val monitorNativeCrashes: Boolean = false,
    val killProcessAfterError: Boolean = false,

    // 连接模式
    val connectionMode: ConnectionMode = ConnectionMode.WIRELESS
) {
    val eventTotal: Int
        get() = eventTouch + eventMotion + eventTrackball +
                eventNav + eventMajorNav + eventSysKeys +
                eventAppSwitch + eventOther

    val isValid: Boolean
        get() = selectedApp != null &&
                eventTotal == 100 &&
                eventCount >= 50 &&
                throttle >= 100
}

enum class EventType {
    TOUCH, MOTION, TRACKBALL, NAV, MAJOR_NAV, SYSKEYS, APPSWITCH, OTHER
}

enum class AdvancedOption {
    IGNORE_CRASHES, IGNORE_TIMEOUTS, IGNORE_SECURITY, MONITOR_NATIVE, KILL_ON_ERROR
}
