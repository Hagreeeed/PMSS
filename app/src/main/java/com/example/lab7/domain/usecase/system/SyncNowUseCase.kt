package com.example.lab7.domain.usecase.system

import com.example.lab7.domain.system.SmartSystem

/** Негайна синхронізація. Повертає false, якщо мережі немає і відправляти нікуди. */
class SyncNowUseCase(private val system: SmartSystem) {
    operator fun invoke(): Boolean {
        if (!system.state.value.cloud.online) return false
        system.syncNow()
        return true
    }
}
