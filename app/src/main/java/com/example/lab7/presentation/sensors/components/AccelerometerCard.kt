package com.example.lab7.presentation.sensors.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ScreenRotation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.domain.model.Acceleration
import com.example.lab7.presentation.common.components.SectionCard
import com.example.lab7.presentation.sensors.TiltPosition
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun AccelerometerCard(
    acceleration: Acceleration?,
    tilt: TiltPosition,
    available: Boolean,
    running: Boolean,
    modifier: Modifier = Modifier,
) {
    SectionCard("Акселерометр, м/с²", modifier = modifier, icon = Icons.Outlined.ScreenRotation,
        trailing = { SensorAvailability(available, running) }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            AxisValue("X", acceleration?.x)
            AxisValue("Y", acceleration?.y)
            AxisValue("Z", acceleration?.z)
        }
        TiltIndicator(tilt.takeIf { acceleration != null }, Modifier.align(Alignment.CenterHorizontally))
    }
}

@Preview
@Composable
private fun AccelerometerCardPreview() {
    LightTrackerTheme {
        AccelerometerCard(Acceleration(2.1f, 9.4f, 0.8f), TiltPosition(0.21f, -0.96f), available = true, running = true)
    }
}
