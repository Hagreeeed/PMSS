package com.example.lab7.domain.usecase.system

import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.system.SmartSystem
import kotlinx.coroutines.flow.StateFlow

class ObserveSystemStateUseCase(private val system: SmartSystem) {
    operator fun invoke(): StateFlow<SystemState> = system.state
}
