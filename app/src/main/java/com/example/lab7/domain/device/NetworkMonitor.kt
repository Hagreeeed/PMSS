package com.example.lab7.domain.device

import kotlinx.coroutines.flow.Flow

interface NetworkMonitor {
    val online: Flow<Boolean>
}
