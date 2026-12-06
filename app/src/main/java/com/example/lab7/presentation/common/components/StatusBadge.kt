package com.example.lab7.presentation.common.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.StatusColors

/** Капсула зі станом: кольорова точка і короткий текст. */
@Composable
fun StatusBadge(text: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = color.copy(alpha = 0.16f), shape = MaterialTheme.shapes.extraLarge) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StatusDot(color, size = 8.dp)
            Text(text, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Preview
@Composable
private fun StatusBadgePreview() {
    LightTrackerTheme { StatusBadge("SYNCED", StatusColors.Ok) }
}
