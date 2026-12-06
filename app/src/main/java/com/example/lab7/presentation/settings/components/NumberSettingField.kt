package com.example.lab7.presentation.settings.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.SettingsField
import com.example.lab7.presentation.common.text.toText
import com.example.lab7.presentation.theme.LightTrackerTheme

/** Числове поле налаштувань з підказкою або текстом помилки під ним. */
@Composable
fun NumberSettingField(
    field: SettingsField,
    value: String,
    error: FieldError?,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val ui = field.ui()
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(ui.label) },
        suffix = { Text(ui.unit) },
        supportingText = { Text(error?.toText(ui.unit) ?: ui.hint) },
        isError = error != null,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
        modifier = modifier.fillMaxWidth(),
    )
}

@Preview(showBackground = true)
@Composable
private fun NumberSettingFieldPreview() {
    LightTrackerTheme { NumberSettingField(SettingsField.LAMP_ON_BELOW, "300", null, onValueChange = {}) }
}

@Preview(showBackground = true)
@Composable
private fun NumberSettingFieldErrorPreview() {
    LightTrackerTheme {
        NumberSettingField(SettingsField.LAMP_OFF_AT, "305", FieldError.TooCloseTo(SettingsField.LAMP_ON_BELOW, 10f), onValueChange = {})
    }
}
