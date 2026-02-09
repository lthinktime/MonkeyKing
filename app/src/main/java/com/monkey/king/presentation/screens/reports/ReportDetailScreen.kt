package com.monkey.king.presentation.screens.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.monkey.king.data.local.database.entities.MonkeyTestEntity
import com.monkey.king.data.models.TestStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportDetailScreen(
    reportId: Long,
    viewModel: ReportDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(reportId) {
        viewModel.load(reportId)
    }

    when {
        uiState.isLoading -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
        }
        uiState.error != null -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                androidx.compose.material3.Icon(
                    Icons.Filled.Error,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.error ?: "未知错误",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        uiState.report != null -> {
            ReportDetailContent(report = uiState.report!!)
        }
    }
}

@Composable
private fun ReportDetailContent(report: MonkeyTestEntity) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionCard(title = "概览") {
            KeyValueRow("应用名称", report.appName)
            KeyValueRow("包名", report.packageName)
            KeyValueRow("状态", statusLabel(report.status))
            KeyValueRow("开始时间", formatDate(report.startTime))
            KeyValueRow("结束时间", report.endTime?.let { formatDate(it) } ?: "运行中")
            KeyValueRow("耗时", formatDuration(report.startTime, report.endTime))
            KeyValueRow("事件总数", report.eventCount.toString())
            KeyValueRow("崩溃次数", report.crashCount.toString())
            KeyValueRow("ANR次数", report.anrCount.toString())
            KeyValueRow("延迟(ms)", report.throttle.toString())
            KeyValueRow("随机种子", report.seed?.toString() ?: "未设置")
        }

        SectionCard(title = "事件比例") {
            KeyValueRow("Touch", report.eventTouch.toString())
            KeyValueRow("Motion", report.eventMotion.toString())
            KeyValueRow("Trackball", report.eventTrackball.toString())
            KeyValueRow("Nav", report.eventNav.toString())
            KeyValueRow("MajorNav", report.eventMajorNav.toString())
            KeyValueRow("SysKeys", report.eventSysKeys.toString())
            KeyValueRow("AppSwitch", report.eventAppSwitch.toString())
            KeyValueRow("Other", report.eventOther.toString())
        }

        SectionCard(title = "高级选项") {
            KeyValueRow("忽略崩溃", yesNo(report.ignoreCrashes))
            KeyValueRow("忽略超时", yesNo(report.ignoreTimeouts))
            KeyValueRow("忽略安全异常", yesNo(report.ignoreSecurityExceptions))
            KeyValueRow("监控Native崩溃", yesNo(report.monitorNativeCrashes))
            KeyValueRow("错误后杀进程", yesNo(report.killProcessAfterError))
        }

        SectionCard(title = "设备信息") {
            KeyValueRow("设备型号", report.deviceModel)
            KeyValueRow("Android版本", report.androidVersion)
            KeyValueRow("连接方式", report.connectionMode.name)
        }

        if (report.logPath.isNotBlank()) {
            SectionCard(title = "日志输出") {
                SelectionContainer {
                    Text(
                        text = report.logPath,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun KeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

private fun yesNo(value: Boolean): String = if (value) "是" else "否"

private fun statusLabel(status: TestStatus): String = when (status) {
    TestStatus.COMPLETED -> "完成"
    TestStatus.RUNNING -> "运行中"
    TestStatus.FAILED -> "失败"
    TestStatus.CANCELLED -> "已取消"
}

private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun formatDuration(start: Long, end: Long?): String {
    if (end == null) return "运行中"
    val duration = end - start
    val minutes = duration / 60000
    val seconds = (duration % 60000) / 1000
    return "${minutes}分${seconds}秒"
}
