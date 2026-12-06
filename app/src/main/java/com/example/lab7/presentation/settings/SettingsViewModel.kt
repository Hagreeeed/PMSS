package com.example.lab7.presentation.settings

import androidx.lifecycle.viewModelScope
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ResetSettingsUseCase
import com.example.lab7.domain.usecase.settings.SaveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ValidateSettingsUseCase
import com.example.lab7.domain.validation.NumberInput
import com.example.lab7.domain.validation.SettingsInput
import com.example.lab7.domain.validation.SettingsValidation
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

/**
 * Форма порогів тривоги. Кожна зміна поля перевіряється одразу, тому кнопка «Зберегти»
 * доступна лише для коректних значень; ті самі перевірки повторює SaveSettingsUseCase.
 */
class SettingsViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val validateSettings: ValidateSettingsUseCase,
    private val saveSettings: SaveSettingsUseCase,
    private val resetSettings: ResetSettingsUseCase,
    private val errorMapper: ErrorMessageMapper,
    private val logger: AppLogger,
) : MviViewModel<SettingsState, SettingsAction, SettingsEvent>(SettingsState()) {
    private var replaceInput = true

    init {
        viewModelScope.launch {
            observeSettings()
                .catch { error ->
                    fail("Не вдалося прочитати налаштування", error)
                    setState { copy(loading = false) }
                }
                .collect { settings ->
                    setState {
                        val keepEdits = !replaceInput && dirty
                        copy(
                            loading = false,
                            saved = settings,
                            input = if (keepEdits) input else SettingsInput.from(settings),
                            errors = if (keepEdits) errors else emptyMap(),
                        )
                    }
                    replaceInput = false
                }
        }
    }

    override fun onAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.FieldChanged -> updateInput(currentState.input.with(action.field, NumberInput.sanitize(action.text)))
            is SettingsAction.AiEnabledChanged -> updateInput(currentState.input.copy(aiEnabled = action.enabled))
            is SettingsAction.VibrateChanged -> updateInput(currentState.input.copy(vibrateOnAlert = action.enabled))
            SettingsAction.Save -> save()
            SettingsAction.Discard -> setState { copy(input = SettingsInput.from(saved), errors = emptyMap()) }
            SettingsAction.ResetDefaults -> reset()
        }
    }

    private fun updateInput(input: SettingsInput) {
        val errors = when (val result = validateSettings(input)) {
            is SettingsValidation.Valid -> emptyMap()
            is SettingsValidation.Invalid -> result.errors
        }
        setState { copy(input = input, errors = errors) }
    }

    private fun save() {
        if (currentState.saving) return
        val input = currentState.input
        setState { copy(saving = true) }
        viewModelScope.launch {
            try {
                when (val result = saveSettings(input)) {
                    is SettingsValidation.Valid -> {
                        replaceInput = true
                        sendEvent(SettingsEvent.ShowMessage("Налаштування збережено"))
                    }
                    is SettingsValidation.Invalid -> {
                        setState { copy(errors = result.errors) }
                        sendEvent(SettingsEvent.ShowMessage("Перевірте виділені поля"))
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                fail("Не вдалося зберегти налаштування", error)
            } finally {
                setState { copy(saving = false) }
            }
        }
    }

    private fun reset() {
        viewModelScope.launch {
            try {
                replaceInput = true
                resetSettings()
                sendEvent(SettingsEvent.ShowMessage("Відновлено стандартні значення"))
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                replaceInput = false
                fail("Не вдалося скинути налаштування", error)
            }
        }
    }

    private fun fail(message: String, error: Throwable) {
        logger.e(LogTags.UI, message, error)
        sendEvent(SettingsEvent.ShowMessage(errorMapper.map(error)))
    }
}
