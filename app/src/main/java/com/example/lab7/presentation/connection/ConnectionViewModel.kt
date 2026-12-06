package com.example.lab7.presentation.connection

import androidx.lifecycle.viewModelScope
import com.example.lab7.domain.model.ble.HubAction
import com.example.lab7.domain.usecase.hub.ControlHubUseCase
import com.example.lab7.domain.usecase.hub.ObserveHubUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.domain.usecase.system.SyncNowUseCase
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class ConnectionViewModel(
    hubUrl: String,
    observeHub: ObserveHubUseCase,
    observeSystem: ObserveSystemStateUseCase,
    private val controlHub: ControlHubUseCase,
    private val syncNow: SyncNowUseCase,
) : MviViewModel<ConnectionState, ConnectionAction, ConnectionEvent>(ConnectionState(hubUrl = hubUrl)) {

    init {
        viewModelScope.launch { observeHub().collect { ble -> setState { copy(ble = ble) } } }
        viewModelScope.launch {
            observeSystem().collect { s ->
                setState { copy(cloud = s.cloud, mode = s.mode, remoteStatus = s.remoteStatus, log = s.log) }
            }
        }
    }

    override fun onAction(action: ConnectionAction) {
        when (action) {
            is ConnectionAction.Hub -> controlHub(action.action)
            ConnectionAction.ToggleNotifications ->
                controlHub(if (currentState.ble.notificationsEnabled) HubAction.NOTIFY_OFF else HubAction.NOTIFY_ON)
            ConnectionAction.SyncNow -> if (!syncNow()) {
                sendEvent(ConnectionEvent.ShowMessage("Немає мережі: записи відправляться автоматично"))
            }
        }
    }
}
