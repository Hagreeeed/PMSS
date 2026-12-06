package com.example.lab7.domain.usecase.history

import com.example.lab7.domain.repository.ReadingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveHistoryUseCase(private val repository: ReadingRepository) {
    operator fun invoke(measurementLimit: Int = 50, eventLimit: Int = 30): Flow<HistorySummary> =
        combine(repository.measurements(measurementLimit), repository.events(eventLimit)) { measurements, events ->
            val values = measurements.mapNotNull { it.lux }
            HistorySummary(
                measurements = measurements,
                events = events,
                minLux = values.minOrNull(),
                maxLux = values.maxOrNull(),
                averageLux = values.takeIf { it.isNotEmpty() }?.average()?.toFloat(),
            )
        }
}
