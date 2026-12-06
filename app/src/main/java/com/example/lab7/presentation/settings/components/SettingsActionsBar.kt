package com.example.lab7.presentation.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7.presentation.theme.LightTrackerTheme

@Composable
fun SettingsActionsBar(
    canSave: Boolean,
    dirty: Boolean,
    isDefault: Boolean,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave, enabled = canSave, modifier = Modifier.weight(1f)) { Text("Зберегти") }
            OutlinedButton(onClick = onDiscard, enabled = dirty, modifier = Modifier.weight(1f)) { Text("Скасувати") }
        }
        TextButton(onClick = onReset, enabled = !isDefault || dirty) { Text("Відновити стандартні значення") }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsActionsBarPreview() {
    LightTrackerTheme { SettingsActionsBar(canSave = true, dirty = true, isDefault = false, onSave = {}, onDiscard = {}, onReset = {}) }
}
