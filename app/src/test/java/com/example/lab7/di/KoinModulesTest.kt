package com.example.lab7.di

import com.example.lab7.core.logging.AppLogger
import com.example.lab7.domain.device.Actuator
import com.example.lab7.domain.device.BleHub
import com.example.lab7.domain.device.HubLink
import com.example.lab7.domain.device.LightClassifier
import com.example.lab7.domain.device.NetworkMonitor
import com.example.lab7.domain.device.SensorSource
import com.example.lab7.domain.repository.ReadingRepository
import com.example.lab7.domain.repository.RemoteCommandRepository
import com.example.lab7.domain.repository.RuleRepository
import com.example.lab7.domain.repository.SettingsRepository
import com.example.lab7.domain.system.SmartSystem
import com.example.lab7.fakes.FakeActuator
import com.example.lab7.fakes.FakeBleHub
import com.example.lab7.fakes.FakeClassifier
import com.example.lab7.fakes.FakeNetwork
import com.example.lab7.fakes.FakeReadings
import com.example.lab7.fakes.FakeRemote
import com.example.lab7.fakes.FakeRules
import com.example.lab7.fakes.FakeSensors
import com.example.lab7.fakes.FakeSettings
import com.example.lab7.fakes.RecordingLogger
import com.example.lab7.presentation.connection.ConnectionViewModel
import com.example.lab7.presentation.dashboard.DashboardViewModel
import com.example.lab7.presentation.history.HistoryViewModel
import com.example.lab7.presentation.root.RootViewModel
import com.example.lab7.presentation.rules.RulesViewModel
import com.example.lab7.presentation.sensors.SensorsViewModel
import com.example.lab7.presentation.settings.SettingsViewModel
import com.example.lab7.util.MainDispatcherRule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.koin.dsl.bind
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/** Граф Koin збирається: domain і presentation отримують усі залежності (Android-частину замінено фейками). */
@OptIn(ExperimentalCoroutinesApi::class)
class KoinModulesTest {
    @get:Rule val main = MainDispatcherRule()

    private val fakeData = module {
        single<AppLogger> { RecordingLogger() }
        single(Qualifiers.AppScope) { CoroutineScope(SupervisorJob() + Dispatchers.Main) }
        single(Qualifiers.ComputeDispatcher) { Dispatchers.Default }
        single(Qualifiers.HubUrl) { "http://hub/" }
        single<ReadingRepository> { FakeReadings() }
        single<RuleRepository> { FakeRules() }
        single<SettingsRepository> { FakeSettings() }
        single<RemoteCommandRepository> { FakeRemote() }
        single<SensorSource> { FakeSensors() }
        single<NetworkMonitor> { FakeNetwork() }
        single<Actuator> { FakeActuator() }
        factory<LightClassifier> { FakeClassifier() }
        single { FakeBleHub() } bind BleHub::class bind HubLink::class
    }

    @Test fun everyViewModelCanBeCreated() {
        val koin = koinApplication { modules(fakeData, domainModule, presentationModule) }.koin
        koin.get<SmartSystem>()
        koin.get<RootViewModel>()
        koin.get<DashboardViewModel>()
        koin.get<HistoryViewModel>()
        koin.get<RulesViewModel>()
        koin.get<SensorsViewModel>()
        koin.get<SettingsViewModel>()
        assertEquals("http://hub/", koin.get<ConnectionViewModel>().state.value.hubUrl)
    }
}
