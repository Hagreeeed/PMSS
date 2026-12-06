package com.example.lab7.presentation.sensors.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.common.components.StatusBadge
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.StatusColors

@Composable
fun SensorAvailability(available: Boolean, running: Boolean, modifier: Modifier = Modifier) {
    when {
        !available -> StatusBadge("датчика немає", StatusColors.Critical, modifier)
        !running -> StatusBadge("зчитування зупинено", StatusColors.Neutral, modifier)
        else -> StatusBadge("активний", StatusColors.Ok, modifier)
    }
}

@Preview
@Composable
private fun SensorAvailabilityPreview() {
    LightTrackerTheme { SensorAvailability(available = true, running = true) }
}
