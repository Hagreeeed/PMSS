package com.example.lab7.presentation.dashboard

import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.Reading
import com.example.lab7.domain.model.SystemState
import com.example.lab7.domain.model.ble.BlePhase

data class DashboardState(
    val system: SystemState = SystemState(),
    val blePhase: BlePhase = BlePhase.DISCONNECTED,
    val latest: List<Reading> = emptyList(),
)

sealed interface DashboardAction {
    data class SetMode(val mode: ControlMode) : DashboardAction
    data class Lamp(val on: Boolean) : DashboardAction
    data object TestVibration : DashboardAction
    data object ConnectHub : DashboardAction
    data object DisconnectHub : DashboardAction
    data object SyncNow : DashboardAction
}

sealed interface DashboardEvent {
    data class ShowMessage(val text: String) : DashboardEvent
}
