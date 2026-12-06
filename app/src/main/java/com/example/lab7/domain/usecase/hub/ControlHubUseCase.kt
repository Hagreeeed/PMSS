package com.example.lab7.domain.usecase.hub

import com.example.lab7.domain.device.BleHub
import com.example.lab7.domain.model.ble.HubAction

class ControlHubUseCase(private val hub: BleHub) {
    operator fun invoke(action: HubAction) = when (action) {
        HubAction.SCAN -> hub.scan()
        HubAction.CONNECT -> hub.connect()
        HubAction.QUICK_CONNECT -> hub.quickConnect()
        HubAction.DISCONNECT -> hub.disconnect()
        HubAction.READ -> hub.readData()
        HubAction.NOTIFY_ON -> hub.setNotifications(true)
        HubAction.NOTIFY_OFF -> hub.setNotifications(false)
        HubAction.INTERFERENCE -> hub.simulateInterference()
    }
}
