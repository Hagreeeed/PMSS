package com.example.lab7.presentation.rules

import androidx.lifecycle.viewModelScope
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.domain.usecase.rules.AddRuleResult
import com.example.lab7.domain.usecase.rules.AddRuleUseCase
import com.example.lab7.domain.usecase.rules.DeleteRuleUseCase
import com.example.lab7.domain.usecase.rules.ObserveRulesUseCase
import com.example.lab7.domain.usecase.rules.ToggleRuleUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.domain.validation.NumberInput
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class RulesViewModel(
    observeRules: ObserveRulesUseCase,
    observeSystem: ObserveSystemStateUseCase,
    private val addRule: AddRuleUseCase,
    private val toggleRule: ToggleRuleUseCase,
    private val deleteRule: DeleteRuleUseCase,
    private val errorMapper: ErrorMessageMapper,
    private val logger: AppLogger,
) : MviViewModel<RulesState, RulesAction, RulesEvent>(RulesState()) {

    init {
        viewModelScope.launch {
            observeRules()
                .catch { error -> fail("Не вдалося прочитати правила", error) }
                .collect { rules -> setState { copy(rules = rules) } }
        }
        viewModelScope.launch {
            observeSystem().map { s -> s.activeRules.map { it.id }.toSet() }.distinctUntilChanged()
                .collect { ids -> setState { copy(activeIds = ids) } }
        }
    }

    override fun onAction(action: RulesAction) {
        when (action) {
            is RulesAction.SelectMetric -> setState {
                // Від'ємні пороги має сенс вводити лише для прискорення.
                copy(metric = action.metric, threshold = NumberInput.sanitize(threshold, action.metric.min < 0f), thresholdError = null)
            }
            is RulesAction.SelectOperator -> setState { copy(operator = action.operator) }
            is RulesAction.SelectAction -> setState { copy(action = action.action) }
            is RulesAction.ThresholdChanged -> setState {
                copy(threshold = NumberInput.sanitize(action.text, metric.min < 0f), thresholdError = null)
            }
            RulesAction.Add -> add()
            is RulesAction.Toggle -> launchSafely("Не вдалося змінити правило") { toggleRule(action.rule) }
            is RulesAction.Delete -> launchSafely("Не вдалося видалити правило") {
                deleteRule(action.rule.id)
                sendEvent(RulesEvent.ShowMessage("Правило видалено"))
            }
        }
    }

    private fun add() {
        if (currentState.saving) return
        val s = currentState
        setState { copy(saving = true) }
        launchSafely("Не вдалося додати правило", onFinally = { setState { copy(saving = false) } }) {
            when (val result = addRule(s.metric, s.operator, s.threshold, s.action)) {
                is AddRuleResult.Added -> {
                    setState { copy(threshold = "", thresholdError = null) }
                    sendEvent(RulesEvent.ShowMessage("Додано: ${result.rule.title}"))
                }
                is AddRuleResult.InvalidThreshold -> setState { copy(thresholdError = result.error) }
                AddRuleResult.Duplicate -> sendEvent(RulesEvent.ShowMessage("Таке правило вже є"))
                AddRuleResult.LimitReached -> sendEvent(RulesEvent.ShowMessage("Можна мати не більше ${AddRuleUseCase.MAX_RULES} правил"))
            }
        }
    }

    private fun launchSafely(errorLog: String, onFinally: () -> Unit = {}, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                fail(errorLog, error)
            } finally {
                onFinally()
            }
        }
    }

    private fun fail(message: String, error: Throwable) {
        logger.e(LogTags.UI, message, error)
        sendEvent(RulesEvent.ShowMessage(errorMapper.map(error)))
    }
}
