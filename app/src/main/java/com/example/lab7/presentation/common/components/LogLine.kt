package com.example.lab7.presentation.common.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.presentation.theme.LightTrackerTheme
import com.example.lab7.presentation.theme.MonoStyle

/** Рядок журналу моноширинним шрифтом. */
@Composable
fun LogLine(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier = modifier, style = MonoStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Preview(showBackground = true)
@Composable
private fun LogLinePreview() {
    LightTrackerTheme { LogLine("12:04:10  Лампа ON: Мало світла: < 300 лк") }
}
