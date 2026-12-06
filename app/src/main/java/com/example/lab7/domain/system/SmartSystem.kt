package com.example.lab7.domain.system

import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.SystemError
import com.example.lab7.domain.model.SystemState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Наскрізна система моніторингу. Use case-и працюють з цим інтерфейсом, а не з реалізацією. */
interface SmartSystem {
    val state: StateFlow<SystemState>

    /** Помилки, про які треба повідомити користувача. Кожна надходить один раз. */
    val errors: Flow<SystemError>

    fun start()
    fun stop()
    fun setMode(mode: ControlMode)
    fun manualLamp(on: Boolean)
    fun testVibration()
    fun syncNow()
}
