package com.example.lab7.presentation.history

import com.example.lab7.domain.usecase.history.HistorySummary

/** Скільки останніх вимірювань показати на графіку. */
enum class HistoryRange(val points: Int, val label: String) {
    SHORT(30, "30"),
    MEDIUM(60, "60"),
    LONG(120, "120"),
}

data class HistoryState(
    val range: HistoryRange = HistoryRange.MEDIUM,
    val summary: HistorySummary = HistorySummary(),
    val loading: Boolean = true,
)

sealed interface HistoryAction {
    data class SelectRange(val range: HistoryRange) : HistoryAction
}

sealed interface HistoryEvent {
    data class ShowMessage(val text: String) : HistoryEvent
}
