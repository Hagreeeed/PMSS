package com.example.lab7.presentation.sensors.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.common.format.formatAxis
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun AxisValue(name: String, value: Float?, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelLarge)
        Text(formatAxis(value), style = MaterialTheme.typography.titleLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun AxisValuePreview() {
    LightTrackerTheme { AxisValue("X", 0.42f) }
}
