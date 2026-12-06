package com.example.lab7.domain.model.ble

enum class BlePhase {
    DISCONNECTED, SCANNING, CONNECTING, CONNECTED, DATA_TRANSFER;

    val isConnected: Boolean get() = this == CONNECTED || this == DATA_TRANSFER
    val isBusy: Boolean get() = this == SCANNING || this == CONNECTING || this == DATA_TRANSFER
}
