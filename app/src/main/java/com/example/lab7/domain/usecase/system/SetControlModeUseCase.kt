package com.example.lab7.domain.usecase.system

import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.system.SmartSystem

class SetControlModeUseCase(private val system: SmartSystem) {
    operator fun invoke(mode: ControlMode) = system.setMode(mode)
}
