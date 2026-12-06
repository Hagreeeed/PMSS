package com.example.lab7.domain.usecase.system

import com.example.lab7.domain.system.SmartSystem

class TestVibrationUseCase(private val system: SmartSystem) {
    operator fun invoke() = system.testVibration()
}
