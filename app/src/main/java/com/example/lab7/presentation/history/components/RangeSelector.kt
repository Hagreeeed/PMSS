package com.example.lab7.presentation.history.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.presentation.history.HistoryRange
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun RangeSelector(selected: HistoryRange, onSelect: (HistoryRange) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HistoryRange.entries.forEach { range ->
            FilterChip(
                selected = selected == range,
                onClick = { onSelect(range) },
                label = { Text("${range.label} точок") },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RangeSelectorPreview() {
    LightTrackerTheme { RangeSelector(HistoryRange.MEDIUM, onSelect = {}) }
}
