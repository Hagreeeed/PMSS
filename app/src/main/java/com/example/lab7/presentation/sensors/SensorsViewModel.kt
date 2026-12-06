package com.example.lab7.presentation.sensors

import androidx.lifecycle.viewModelScope
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class SensorsViewModel(observeSystem: ObserveSystemStateUseCase) :
    MviViewModel<SensorsState, SensorsAction, SensorsEvent>(SensorsState()) {

    init {
        viewModelScope.launch {
            observeSystem().collect { s ->
                val acceleration = s.sensors.acceleration
                val tilt = acceleration?.let { tiltPosition(it.x, it.y) } ?: TiltPosition(0f, 0f)
                setState { copy(running = s.running, sensors = s.sensors, tilt = tilt) }
            }
        }
    }

    override fun onAction(action: SensorsAction) = Unit
}
