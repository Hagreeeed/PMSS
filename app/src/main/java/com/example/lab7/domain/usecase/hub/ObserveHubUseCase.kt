package com.example.lab7.domain.usecase.hub

import com.example.lab7.domain.device.BleHub
import com.example.lab7.domain.model.ble.BleState
import kotlinx.coroutines.flow.StateFlow

class ObserveHubUseCase(private val hub: BleHub) {
    operator fun invoke(): StateFlow<BleState> = hub.state
}
