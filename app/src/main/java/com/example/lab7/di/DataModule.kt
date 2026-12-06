package com.example.lab7.di

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.lab7.core.logging.AppLogger
import com.example.lab7.core.logging.LogTags
import com.example.lab7.data.ble.MockBleHub
import com.example.lab7.data.device.AndroidActuator
import com.example.lab7.data.device.AndroidNetworkMonitor
import com.example.lab7.data.device.AndroidSensorSource
import com.example.lab7.data.device.TfliteLightClassifier
import com.example.lab7.data.local.db.AppDatabase
import com.example.lab7.data.remote.RetrofitFactory
import com.example.lab7.data.repository.ReadingRepositoryImpl
import com.example.lab7.data.repository.RemoteCommandRepositoryImpl
import com.example.lab7.data.repository.RuleRepositoryImpl
import com.example.lab7.data.repository.SettingsRepositoryImpl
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
import java.util.UUID
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.bind
import org.koin.dsl.module

/** Реалізації інтерфейсів domain: Room, DataStore, Retrofit, датчики, актуатори, BLE. */
val dataModule = module {
    single { AppDatabase.create(androidContext()) }
    single { get<AppDatabase>().readingDao() }
    single { get<AppDatabase>().ruleDao() }
    single { PreferenceDataStoreFactory.create { androidContext().preferencesDataStoreFile("alert_settings") } }
    single {
        val logger = get<AppLogger>()
        RetrofitFactory.create(get(Qualifiers.HubUrl), get<HttpLoggingInterceptor.Level>()) { logger.d(LogTags.HTTP, it) }
    }
    single(Qualifiers.DeviceId) {
        val prefs = androidContext().getSharedPreferences("device", Context.MODE_PRIVATE)
        prefs.getString("id", null) ?: UUID.randomUUID().toString().also { prefs.edit().putString("id", it).apply() }
    }

    single<ReadingRepository> { ReadingRepositoryImpl(get(), get(), get(Qualifiers.DeviceId)) }
    single<RuleRepository> { RuleRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get(), get(), get()) }
    single<RemoteCommandRepository> { RemoteCommandRepositoryImpl(get()) }

    single<SensorSource> { AndroidSensorSource(androidContext()) }
    single<NetworkMonitor> { AndroidNetworkMonitor(androidContext()) }
    single<Actuator> { AndroidActuator(androidContext(), get()) }
    factory<LightClassifier> { TfliteLightClassifier(androidContext()) }
    single { MockBleHub(get(Qualifiers.AppScope), logger = get()) } bind BleHub::class bind HubLink::class
}
