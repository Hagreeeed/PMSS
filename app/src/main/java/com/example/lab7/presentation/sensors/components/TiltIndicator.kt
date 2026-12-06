package com.example.lab7.presentation.sensors.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.presentation.sensors.TiltPosition
import com.example.lab7.presentation.theme.LightTrackerTheme

/** «Рівень»: кулька зміщується за проєкцією X/Y акселерометра. */
@Composable
fun TiltIndicator(position: TiltPosition?, modifier: Modifier = Modifier) {
    val ballColor = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier.size(180.dp)) {
        val radius = size.minDimension / 2f - 8.dp.toPx()
        val ball = 12.dp.toPx()
        drawCircle(outline, radius, center, style = Stroke(2.dp.toPx()))
        drawCircle(outline, radius / 2f, center, style = Stroke(1.dp.toPx()))
        drawLine(outline, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y))
        drawLine(outline, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius))
        if (position != null) {
            val travel = radius - ball
            drawCircle(ballColor, ball, Offset(center.x + position.x * travel, center.y + position.y * travel))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TiltIndicatorPreview() {
    LightTrackerTheme { TiltIndicator(TiltPosition(0.3f, -0.2f)) }
}
