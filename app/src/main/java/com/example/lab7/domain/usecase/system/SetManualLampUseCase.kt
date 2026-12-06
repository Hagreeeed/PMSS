package com.example.lab7.domain.usecase.system

import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.system.SmartSystem

/** Ручне керування лампою дозволене тільки в режимі MANUAL. */
class SetManualLampUseCase(private val system: SmartSystem) {
    operator fun invoke(on: Boolean): Boolean {
        if (system.state.value.mode != ControlMode.MANUAL) return false
        system.manualLamp(on)
        return true
    }
}
