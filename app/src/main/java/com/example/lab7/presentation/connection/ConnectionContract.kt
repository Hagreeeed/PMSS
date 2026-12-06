package com.example.lab7.presentation.connection

import com.example.lab7.domain.model.CloudStatus
import com.example.lab7.domain.model.ControlMode
import com.example.lab7.domain.model.ble.BleState
import com.example.lab7.domain.model.ble.HubAction

data class ConnectionState(
    val ble: BleState = BleState(),
    val cloud: CloudStatus = CloudStatus(),
    val mode: ControlMode = ControlMode.AUTO,
    val remoteStatus: String = "—",
    val hubUrl: String = "",
    val log: List<String> = emptyList(),
)

sealed interface ConnectionAction {
    data class Hub(val action: HubAction) : ConnectionAction
    data object ToggleNotifications : ConnectionAction
    data object SyncNow : ConnectionAction
}

sealed interface ConnectionEvent {
    data class ShowMessage(val text: String) : ConnectionEvent
}
