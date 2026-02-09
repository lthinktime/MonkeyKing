package com.monkey.king.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monkey.king.data.models.ConnectionMode

@Composable
fun ConnectionModeCard(
    selectedMode: ConnectionMode,
    onModeChange: (ConnectionMode) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "连接模式",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedMode == ConnectionMode.WIRELESS,
                    onClick = { onModeChange(ConnectionMode.WIRELESS) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("无线模式", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "通过WiFi ADB连接",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RadioButton(
                    selected = selectedMode == ConnectionMode.USB,
                    onClick = { onModeChange(ConnectionMode.USB) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("USB模式", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "通过USB调试连接",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
