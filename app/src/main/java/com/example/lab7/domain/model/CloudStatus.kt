package com.example.lab7.domain.model

data class CloudStatus(
    val online: Boolean = false,
    val phase: SyncPhase = SyncPhase.IDLE,
    val pending: Int = 0,
    val lastSyncAt: Long? = null,
    val message: String = "Очікування",
)
