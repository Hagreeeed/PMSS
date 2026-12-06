package com.example.lab7.presentation.dashboard

import androidx.lifecycle.viewModelScope
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.ble.HubAction
import com.example.lab7.domain.usecase.history.ObserveLatestReadingsUseCase
import com.example.lab7.domain.usecase.hub.ControlHubUseCase
import com.example.lab7.domain.usecase.hub.ObserveHubUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.domain.usecase.system.SetControlModeUseCase
import com.example.lab7.domain.usecase.system.SetManualLampUseCase
import com.example.lab7.domain.usecase.system.SyncNowUseCase
import com.example.lab7.domain.usecase.system.TestVibrationUseCase
import com.example.lab7.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

class DashboardViewModel(
    observeSystem: ObserveSystemStateUseCase,
    observeHub: ObserveHubUseCase,
    observeLatest: ObserveLatestReadingsUseCase,
    private val setMode: SetControlModeUseCase,
    private val setManualLamp: SetManualLampUseCase,
    private val testVibration: TestVibrationUseCase,
    private val syncNow: SyncNowUseCase,
    private val controlHub: ControlHubUseCase,
) : MviViewModel<DashboardState, DashboardAction, DashboardEvent>(DashboardState()) {

    init {
        viewModelScope.launch {
            var lastPhase: SyncPhase? = null
            observeSystem().collect { system ->
                setState { copy(system = system) }
                val phase = system.cloud.phase
                if (phase == SyncPhase.OFFLINE && lastPhase != null && lastPhase != SyncPhase.OFFLINE) {
                    sendEvent(DashboardEvent.ShowMessage("Немає мережі. Дані зберігаються локально"))
                }
                lastPhase = phase
            }
        }
        viewModelScope.launch { observeHub().collect { hub -> setState { copy(blePhase = hub.phase) } } }
        viewModelScope.launch { observeLatest(LATEST_COUNT).collect { list -> setState { copy(latest = list) } } }
    }

    override fun onAction(action: DashboardAction) {
        when (action) {
            is DashboardAction.SetMode -> setMode(action.mode)
            is DashboardAction.Lamp -> if (!setManualLamp(action.on)) {
                sendEvent(DashboardEvent.ShowMessage("Лампою можна керувати вручну лише в режимі «Вручну»"))
            }
            DashboardAction.TestVibration -> testVibration()
            DashboardAction.ConnectHub -> controlHub(HubAction.QUICK_CONNECT)
            DashboardAction.DisconnectHub -> controlHub(HubAction.DISCONNECT)
            DashboardAction.SyncNow -> if (!syncNow()) {
                sendEvent(DashboardEvent.ShowMessage("Немає мережі: записи відправляться автоматично"))
            }
        }
    }

    private companion object {
        const val LATEST_COUNT = 5
    }
}
