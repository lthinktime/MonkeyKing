package com.monkey.king.presentation.screens.test

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.monkey.king.data.models.TestState
import com.monkey.king.presentation.components.*

@Composable
fun TestConfigScreen(
    viewModel: TestConfigViewModel = hiltViewModel(),
    onNavigateToAppSelector: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val testState by viewModel.testState.collectAsState()
    val isStartEnabled = uiState.isValid && testState is TestState.Idle

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 应用选择
            item {
                AppSelectionCard(
                    selectedApp = uiState.selectedApp,
                    onClick = onNavigateToAppSelector
                )
            }

            // 事件配置
            item {
                EventConfigCard(
                    eventTouch = uiState.eventTouch,
                    eventMotion = uiState.eventMotion,
                    eventTrackball = uiState.eventTrackball,
                    eventNav = uiState.eventNav,
                    eventMajorNav = uiState.eventMajorNav,
                    eventSysKeys = uiState.eventSysKeys,
                    eventAppSwitch = uiState.eventAppSwitch,
                    eventOther = uiState.eventOther,
                    eventTotal = uiState.eventTotal,
                    onEventChange = { type, value ->
                        viewModel.updateEventPercentage(type, value)
                    }
                )
            }

            // 测试参数
            item {
                TestParamsCard(
                    eventCount = uiState.eventCount,
                    throttle = uiState.throttle,
                    seed = uiState.seed?.toString() ?: "",
                    runTimeMinutes = uiState.runTimeMinutes ?: 0,
                    useRunTime = uiState.useRunTime,
                    onEventCountChange = viewModel::updateEventCount,
                    onThrottleChange = viewModel::updateThrottle,
                    onSeedChange = viewModel::updateSeed,
                    onRunTimeChange = viewModel::updateRunTimeMinutes,
                    onUseRunTimeChange = viewModel::updateUseRunTime
                )
            }

            // 高级选项
            item {
                AdvancedOptionsCard(
                    ignoreCrashes = uiState.ignoreCrashes,
                    ignoreTimeouts = uiState.ignoreTimeouts,
                    ignoreSecurityExceptions = uiState.ignoreSecurityExceptions,
                    monitorNativeCrashes = uiState.monitorNativeCrashes,
                    killProcessAfterError = uiState.killProcessAfterError,
                    onOptionToggle = viewModel::toggleAdvancedOption
                )
            }

            // 连接模式
            item {
                ConnectionModeCard(
                    selectedMode = uiState.connectionMode,
                    onModeChange = viewModel::updateConnectionMode
                )
            }

            // 开始测试按钮
            item {
                Button(
                    onClick = { viewModel.startTest() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = isStartEnabled
                ) {
                    Text(
                        text = when (testState) {
                            is TestState.Idle -> "开始测试"
                            is TestState.Preparing -> "准备中..."
                            is TestState.Running -> "运行中..."
                            else -> "开始测试"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (!uiState.isValid) {
                    Text(
                        text = getValidationMessage(uiState),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // 测试状态对话框
        when (val state = testState) {
            is TestState.Preparing -> {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("准备中") },
                    text = { Text("正在准备测试环境...") },
                    confirmButton = {}
                )
            }
            is TestState.Running -> {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text("测试运行中") },
                    text = {
                        Column {
                            Text("请耐心等待测试完成...")
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = state.progress,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {}
                )
            }
            is TestState.Completed -> {
                AlertDialog(
                    onDismissRequest = { viewModel.resetTestState() },
                    icon = {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = { Text("测试完成") },
                    text = {
                        Column {
                            Text("崩溃次数: ${state.report.crashCount}")
                            Text("ANR次数: ${state.report.anrCount}")
                            Text("执行事件: ${state.report.eventCount}")
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { viewModel.resetTestState() }) {
                            Text("查看报告")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.resetTestState() }) {
                            Text("关闭")
                        }
                    }
                )
            }
            is TestState.Failed -> {
                AlertDialog(
                    onDismissRequest = { viewModel.resetTestState() },
                    icon = {
                        Icon(
                            Icons.Filled.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    title = { Text("测试失败") },
                    text = { Text(state.error) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.resetTestState() }) {
                            Text("确定")
                        }
                    }
                )
            }
            else -> {}
        }

    }
}

private fun getValidationMessage(state: TestConfigUiState): String {
    return when {
        state.selectedApp == null -> "请选择测试应用"
        state.eventTotal != 100 -> "事件比例总和必须等于100%"
        state.eventCount < 50 -> "事件总数不能少于50"
        state.throttle < 100 -> "固定延迟不能少于100ms"
        else -> ""
    }
}
