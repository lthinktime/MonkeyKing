package com.monkey.king.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.monkey.king.presentation.screens.test.EventType

@Composable
fun EventConfigCard(
    eventTouch: Int,
    eventMotion: Int,
    eventTrackball: Int,
    eventNav: Int,
    eventMajorNav: Int,
    eventSysKeys: Int,
    eventAppSwitch: Int,
    eventOther: Int,
    eventTotal: Int,
    onEventChange: (EventType, Float) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "事件配置",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            EventSlider(
                label = "触摸事件",
                value = eventTouch,
                onValueChange = { onEventChange(EventType.TOUCH, it) }
            )

            EventSlider(
                label = "动作事件",
                value = eventMotion,
                onValueChange = { onEventChange(EventType.MOTION, it) }
            )

            EventSlider(
                label = "轨迹球事件",
                value = eventTrackball,
                onValueChange = { onEventChange(EventType.TRACKBALL, it) }
            )

            EventSlider(
                label = "系统按键",
                value = eventSysKeys,
                onValueChange = { onEventChange(EventType.SYSKEYS, it) }
            )

            EventSlider(
                label = "应用切换",
                value = eventAppSwitch,
                onValueChange = { onEventChange(EventType.APPSWITCH, it) }
            )

            EventSlider(
                label = "其他事件",
                value = eventOther,
                onValueChange = { onEventChange(EventType.OTHER, it) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 总和指示器
            LinearProgressIndicator(
                progress = eventTotal / 100f,
                modifier = Modifier.fillMaxWidth(),
                color = if (eventTotal == 100)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )

            Text(
                text = "总计: $eventTotal%",
                style = MaterialTheme.typography.bodySmall,
                color = if (eventTotal == 100)
                    MaterialTheme.colorScheme.onSurface
                else
                    MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun EventSlider(
    label: String,
    value: Int,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "$value%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Slider(
            value = value.toFloat(),
            onValueChange = onValueChange,
            valueRange = 0f..100f,
            steps = 99
        )
    }
}
