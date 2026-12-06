package com.example.lab7.di

import com.example.lab7.BuildConfig
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module

/** Загальні залежності: область корутин застосунку, диспетчер для inference, адреса хаба. */
val appModule = module {
    single(Qualifiers.AppScope) {
        val logger = get<AppLogger>()
        val handler = CoroutineExceptionHandler { _, error -> logger.e(LogTags.CRASH, "Неперехоплена помилка в корутині", error) }
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate + handler)
    }
    single(Qualifiers.ComputeDispatcher) { Dispatchers.Default }
    single(Qualifiers.HubUrl) { BuildConfig.HUB_URL }
}
