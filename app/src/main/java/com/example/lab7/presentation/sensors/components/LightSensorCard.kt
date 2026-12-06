package com.example.lab7.presentation.sensors.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.common.format.formatLux
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Сире значення датчика освітленості без фільтра. */
@Composable
fun LightSensorCard(lux: Float?, available: Boolean, running: Boolean, modifier: Modifier = Modifier) {
    SectionCard("Освітленість (без фільтра)", modifier = modifier, icon = Icons.Outlined.WbSunny,
        trailing = { SensorAvailability(available, running) }) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(formatLux(lux), style = MaterialTheme.typography.displayMedium)
            Text(" лк", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Preview
@Composable
private fun LightSensorCardPreview() {
    LightTrackerTheme { LightSensorCard(512f, available = true, running = true) }
}
