package com.example.lab7.presentation.dashboard.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Перемикач режимів AUTO / MANUAL / REMOTE. */
@Composable
fun ModeSelector(selected: ControlMode, onSelect: (ControlMode) -> Unit, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        ControlMode.entries.forEachIndexed { index, mode ->
            SegmentedButton(
                selected = selected == mode,
                onClick = { onSelect(mode) },
                shape = SegmentedButtonDefaults.itemShape(index, ControlMode.entries.size),
                label = { Text(mode.label) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ModeSelectorPreview() {
    LightTrackerTheme { ModeSelector(ControlMode.MANUAL, onSelect = {}) }
}
