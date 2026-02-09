package com.monkey.king.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun TestParamsCard(
    eventCount: Int,
    throttle: Int,
    seed: String,
    runTimeMinutes: Int,
    useRunTime: Boolean,
    onEventCountChange: (Int) -> Unit,
    onThrottleChange: (Int) -> Unit,
    onSeedChange: (String) -> Unit,
    onRunTimeChange: (Int) -> Unit,
    onUseRunTimeChange: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "测试参数",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 运行模式选择
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = !useRunTime,
                    onClick = { onUseRunTimeChange(false) }
                )
                Text("按事件总数", modifier = Modifier.weight(1f))

                RadioButton(
                    selected = useRunTime,
                    onClick = { onUseRunTimeChange(true) }
                )
                Text("按运行时间")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!useRunTime) {
                var eventCountText by remember(eventCount) { mutableStateOf(eventCount.toString()) }
                OutlinedTextField(
                    value = eventCountText,
                    onValueChange = {
                        eventCountText = it
                        it.toIntOrNull()?.let(onEventCountChange)
                    },
                    label = { Text("事件总数") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("最少50个事件") }
                )
            } else {
                var runTimeText by remember(runTimeMinutes) { mutableStateOf(runTimeMinutes.toString()) }
                OutlinedTextField(
                    value = runTimeText,
                    onValueChange = {
                        runTimeText = it
                        it.toIntOrNull()?.let(onRunTimeChange)
                    },
                    label = { Text("运行时间 (分钟)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("至少运行1分钟") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            var throttleText by remember(throttle) { mutableStateOf(throttle.toString()) }
            OutlinedTextField(
                value = throttleText,
                onValueChange = {
                    throttleText = it
                    it.toIntOrNull()?.let(onThrottleChange)
                },
                label = { Text("固定延迟 (ms)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = { Text("每次事件间隔时间，最少100ms") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = seed,
                onValueChange = onSeedChange,
                label = { Text("随机种子 (可选)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                supportingText = { Text("相同种子可复现测试结果") }
            )
        }
    }
}
