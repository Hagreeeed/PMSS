package com.example.lab7.domain.usecase.history

import com.example.lab7.domain.model.Reading

/** Історія для екрана аналітики: вимірювання для графіка, події і короткі підсумки. */
data class HistorySummary(
    val measurements: List<Reading> = emptyList(),
    val events: List<Reading> = emptyList(),
    val minLux: Float? = null,
    val maxLux: Float? = null,
    val averageLux: Float? = null,
)
