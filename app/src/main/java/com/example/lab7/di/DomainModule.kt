package com.example.lab7.di

import com.example.lab7.domain.system.SmartPipeline
import com.example.lab7.domain.system.SmartSystem
import com.example.lab7.domain.usecase.history.ObserveHistoryUseCase
import com.example.lab7.domain.usecase.history.ObserveLatestReadingsUseCase
import com.example.lab7.domain.usecase.hub.ControlHubUseCase
import com.example.lab7.domain.usecase.hub.ObserveHubUseCase
import com.example.lab7.domain.usecase.rules.AddRuleUseCase
import com.example.lab7.domain.usecase.rules.DeleteRuleUseCase
import com.example.lab7.domain.usecase.rules.ObserveRulesUseCase
import com.example.lab7.domain.usecase.rules.ToggleRuleUseCase
import com.example.lab7.domain.usecase.settings.ObserveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ResetSettingsUseCase
import com.example.lab7.domain.usecase.settings.SaveSettingsUseCase
import com.example.lab7.domain.usecase.settings.ValidateSettingsUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemErrorsUseCase
import com.example.lab7.domain.usecase.system.ObserveSystemStateUseCase
import com.example.lab7.domain.usecase.system.SetControlModeUseCase
import com.example.lab7.domain.usecase.system.SetManualLampUseCase
import com.example.lab7.domain.usecase.system.SyncNowUseCase
import com.example.lab7.domain.usecase.system.TestVibrationUseCase
import com.example.lab7.domain.validation.RuleValidator
import com.example.lab7.domain.validation.SettingsValidator
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/** Бізнес-логіка: SmartPipeline, валідатори й use case-и. */
val domainModule = module {
    single<SmartSystem> {
        SmartPipeline(
            sensors = get(),
            classifierFactory = { get() },
            readings = get(),
            rules = get(),
            settingsRepository = get(),
            network = get(),
            actuator = get(),
            hub = get(),
            remote = get(),
            scope = get(Qualifiers.AppScope),
            computeDispatcher = get(Qualifiers.ComputeDispatcher),
            logger = get(),
        )
    }
    singleOf(::SettingsValidator)
    singleOf(::RuleValidator)

    factoryOf(::ObserveSystemStateUseCase)
    factoryOf(::ObserveSystemErrorsUseCase)
    factoryOf(::SetControlModeUseCase)
    factoryOf(::SetManualLampUseCase)
    factoryOf(::TestVibrationUseCase)
    factoryOf(::SyncNowUseCase)
    factoryOf(::ObserveLatestReadingsUseCase)
    factoryOf(::ObserveHistoryUseCase)
    factoryOf(::ObserveRulesUseCase)
    factoryOf(::AddRuleUseCase)
    factoryOf(::ToggleRuleUseCase)
    factoryOf(::DeleteRuleUseCase)
    factoryOf(::ObserveSettingsUseCase)
    factoryOf(::ValidateSettingsUseCase)
    factoryOf(::SaveSettingsUseCase)
    factoryOf(::ResetSettingsUseCase)
    factoryOf(::ObserveHubUseCase)
    factoryOf(::ControlHubUseCase)
}
