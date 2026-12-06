package com.example.lab7.data.ble

import com.example.lab7.domain.model.ble.BleDevice
import kotlinx.coroutines.delay

class MockBleScanner(private val scanMs: Long = 2_000) {
    suspend fun scan(): List<BleDevice> {
        delay(scanMs)
        return listOf(BleProfile.DEVICE)
    }
}
