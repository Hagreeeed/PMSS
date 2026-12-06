package com.example.lab7.presentation.common.status

import androidx.compose.ui.graphics.Color
import com.example.lab7.domain.model.SyncPhase
import com.example.lab7.domain.model.ble.BlePhase
import com.example.lab7.presentation.theme.StatusColors

fun cloudColor(phase: SyncPhase): Color = when (phase) {
    SyncPhase.SYNCED, SyncPhase.IDLE -> StatusColors.Ok
    SyncPhase.SYNCING -> StatusColors.Warning
    SyncPhase.OFFLINE, SyncPhase.ERROR -> StatusColors.Critical
}

fun bleColor(phase: BlePhase): Color = when {
    phase.isConnected -> StatusColors.Ok
    phase == BlePhase.DISCONNECTED -> StatusColors.Critical
    else -> StatusColors.Warning
}
