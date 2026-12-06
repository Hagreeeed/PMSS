package com.example.lab7.di

import com.example.lab7.presentation.common.error.ErrorMessageMapper
import com.example.lab7.presentation.connection.ConnectionViewModel
import com.example.lab7.presentation.dashboard.DashboardViewModel
import com.example.lab7.presentation.history.HistoryViewModel
import com.example.lab7.presentation.root.RootViewModel
import com.example.lab7.presentation.rules.RulesViewModel
import com.example.lab7.presentation.sensors.SensorsViewModel
import com.example.lab7.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** ViewModel-і екранів. Koin сам підставляє use case-и в конструктори. */
val presentationModule = module {
    singleOf(::ErrorMessageMapper)
    viewModelOf(::RootViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::RulesViewModel)
    viewModelOf(::SensorsViewModel)
    viewModelOf(::SettingsViewModel)
    viewModel { ConnectionViewModel(get(Qualifiers.HubUrl), get(), get(), get(), get()) }
}

/** Усі модулі застосунку. buildTypeModule лежить у src/debug і src/release. */
val appModules = listOf(buildTypeModule, appModule, dataModule, domainModule, presentationModule)
