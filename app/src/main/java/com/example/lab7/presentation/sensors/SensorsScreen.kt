package com.example.lab7.presentation.sensors

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7.presentation.common.preview.PreviewData
import com.example.lab7.presentation.sensors.components.AccelerometerCard
import com.example.lab7.presentation.sensors.components.LightSensorCard
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SensorsRoute(viewModel: SensorsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SensorsScreen(state)
}

@Composable
fun SensorsScreen(state: SensorsState) {
    val sensors = state.sensors
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        LightSensorCard(sensors.lux, sensors.lightAvailable, state.running)
        AccelerometerCard(sensors.acceleration, state.tilt, sensors.accelerometerAvailable, state.running)
    }
}

@Preview(heightDp = 700)
@Composable
private fun SensorsScreenPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SensorsScreen(SensorsState(running = true, sensors = PreviewData.sensors, tilt = tiltPosition(0.4f, 9.7f)))
        }
    }
}
