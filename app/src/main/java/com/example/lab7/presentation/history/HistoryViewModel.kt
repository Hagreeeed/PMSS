package com.example.lab7.presentation.history

import androidx.lifecycle.viewModelScope
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(
    private val observeHistory: ObserveHistoryUseCase,
    private val errorMapper: ErrorMessageMapper,
    private val logger: AppLogger,
) : MviViewModel<HistoryState, HistoryAction, HistoryEvent>(HistoryState()) {
    private val range = MutableStateFlow(HistoryRange.MEDIUM)

    init {
        viewModelScope.launch {
            range.flatMapLatest { observeHistory(measurementLimit = it.points) }
                .catch { error ->
                    logger.e(LogTags.UI, "Не вдалося прочитати історію", error)
                    setState { copy(loading = false) }
                    sendEvent(HistoryEvent.ShowMessage(errorMapper.map(error)))
                }
                .collect { summary -> setState { copy(summary = summary, loading = false) } }
        }
    }

    override fun onAction(action: HistoryAction) {
        when (action) {
            is HistoryAction.SelectRange -> {
                setState { copy(range = action.range) }
                range.value = action.range
            }
        }
    }
}
