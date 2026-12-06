package com.example.lab7.domain.device

import com.example.lab7.domain.model.ble.BleState
import kotlinx.coroutines.flow.StateFlow

/** Повний інтерфейс BLE-хаба для екрана «Зв'язок». Mock можна замінити на BluetoothGatt. */
interface BleHub : HubLink {
    val state: StateFlow<BleState>
    fun scan()
    fun connect()

    /** Пошук і підключення до першого знайденого хаба. */
    fun quickConnect()
    fun disconnect()
    fun readData()
    fun setNotifications(enabled: Boolean)
    fun simulateInterference()
}
