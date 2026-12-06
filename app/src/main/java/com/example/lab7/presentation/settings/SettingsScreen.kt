package com.example.lab7.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lab7.domain.validation.FieldError
import com.example.lab7.domain.validation.SettingsField
import com.example.lab7.presentation.settings.components.NumberSettingField
import com.example.lab7.presentation.settings.components.SettingsActionsBar
import com.example.lab7.presentation.settings.components.SettingsSection
import com.example.lab7.presentation.settings.components.SwitchSettingRow
import com.example.lab7.presentation.theme.LightTrackerTheme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SettingsRoute(snackbarHostState: SnackbarHostState, viewModel: SettingsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SettingsEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    SettingsScreen(state, viewModel::onAction)
}

@Composable
fun SettingsScreen(state: SettingsState, onAction: (SettingsAction) -> Unit) {
    val input = state.input
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (state.loading) LinearProgressIndicator()
        SettingsSection("Пороги освітленості", "Коли система вважає світло недостатнім і вмикає лампу", Icons.Outlined.LightMode) {
            SettingsNumberField(state, SettingsField.LAMP_ON_BELOW, onAction)
            SettingsNumberField(state, SettingsField.LAMP_OFF_AT, onAction)
            SettingsNumberField(state, SettingsField.CONFIRM_SECONDS, onAction)
            SwitchSettingRow(
                "Вібрація при тривозі", "Короткий імпульс, коли вмикається лампа",
                checked = input.vibrateOnAlert, onCheckedChange = { onAction(SettingsAction.VibrateChanged(it)) },
            )
        }
        SettingsSection("AI-детектор затемнення", "Модель TFLite з ЛР6 помічає різку тінь раніше за поріг", Icons.Outlined.AutoAwesome) {
            SwitchSettingRow(
                "Використовувати AI", "Без нього працює лише поріг",
                checked = input.aiEnabled, onCheckedChange = { onAction(SettingsAction.AiEnabledChanged(it)) },
            )
            SettingsNumberField(state, SettingsField.AI_CONFIDENCE_PERCENT, onAction, enabled = input.aiEnabled)
            SettingsNumberField(state, SettingsField.SHADOW_HOLD_SECONDS, onAction, enabled = input.aiEnabled)
        }
        SettingsSection("Хмара", "Записи чекають у Room і відправляються пакетами", Icons.Outlined.CloudSync) {
            SettingsNumberField(state, SettingsField.SYNC_INTERVAL_SECONDS, onAction)
        }
        SettingsActionsBar(
            canSave = state.canSave,
            dirty = state.dirty,
            isDefault = state.isDefault,
            onSave = { onAction(SettingsAction.Save) },
            onDiscard = { onAction(SettingsAction.Discard) },
            onReset = { onAction(SettingsAction.ResetDefaults) },
        )
    }
}

@Composable
private fun SettingsNumberField(state: SettingsState, field: SettingsField, onAction: (SettingsAction) -> Unit, enabled: Boolean = true) {
    NumberSettingField(
        field = field,
        value = state.input.text(field),
        error = state.errors[field],
        onValueChange = { onAction(SettingsAction.FieldChanged(field, it)) },
        enabled = enabled && !state.loading,
    )
}

@Preview(heightDp = 1300)
@Composable
private fun SettingsScreenPreview() {
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) { SettingsScreen(SettingsState(loading = false), onAction = {}) }
    }
}

@Preview(heightDp = 1300)
@Composable
private fun SettingsScreenErrorsPreview() {
    val base = SettingsState(loading = false)
    LightTrackerTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsScreen(
                base.copy(
                    input = base.input.copy(lampOnBelow = "abc", lampOffAt = "305", confirmSeconds = "0"),
                    errors = mapOf(
                        SettingsField.LAMP_ON_BELOW to FieldError.NotANumber,
                        SettingsField.CONFIRM_SECONDS to FieldError.OutOfRange(0.2f, 10f),
                    ),
                ),
                onAction = {},
            )
        }
    }
}
