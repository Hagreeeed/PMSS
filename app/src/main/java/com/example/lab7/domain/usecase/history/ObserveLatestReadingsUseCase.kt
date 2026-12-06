package com.example.lab7.domain.usecase.history

import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.repository.ReadingRepository
import kotlinx.coroutines.flow.Flow

class ObserveLatestReadingsUseCase(private val repository: ReadingRepository) {
    operator fun invoke(limit: Int = 5): Flow<List<Reading>> = repository.latest(limit)
}
