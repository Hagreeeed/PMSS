package com.example.lab7.domain.usecase.system

import com.example.lab7.domain.model.SystemError
import com.example.lab7.domain.system.SmartSystem
import kotlinx.coroutines.flow.Flow

class ObserveSystemErrorsUseCase(private val system: SmartSystem) {
    operator fun invoke(): Flow<SystemError> = system.errors
}
