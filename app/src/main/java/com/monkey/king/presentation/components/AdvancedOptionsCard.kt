package com.monkey.king.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monkey.king.presentation.screens.test.AdvancedOption

@Composable
fun AdvancedOptionsCard(
    ignoreCrashes: Boolean,
    ignoreTimeouts: Boolean,
    ignoreSecurityExceptions: Boolean,
    monitorNativeCrashes: Boolean,
    killProcessAfterError: Boolean,
    onOptionToggle: (AdvancedOption) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "高级选项",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            AdvancedOptionItem(
                label = "忽略崩溃",
                checked = ignoreCrashes,
                onCheckedChange = { onOptionToggle(AdvancedOption.IGNORE_CRASHES) }
            )

            AdvancedOptionItem(
                label = "忽略超时",
                checked = ignoreTimeouts,
                onCheckedChange = { onOptionToggle(AdvancedOption.IGNORE_TIMEOUTS) }
            )

            AdvancedOptionItem(
                label = "忽略安全异常",
                checked = ignoreSecurityExceptions,
                onCheckedChange = { onOptionToggle(AdvancedOption.IGNORE_SECURITY) }
            )

            AdvancedOptionItem(
                label = "监控原生崩溃",
                checked = monitorNativeCrashes,
                onCheckedChange = { onOptionToggle(AdvancedOption.MONITOR_NATIVE) }
            )

            AdvancedOptionItem(
                label = "错误后杀死进程",
                checked = killProcessAfterError,
                onCheckedChange = { onOptionToggle(AdvancedOption.KILL_ON_ERROR) }
            )
        }
    }
}

@Composable
fun AdvancedOptionItem(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
