package com.example.lab7.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.example.lab7.data.local.datastore.SettingsKeys
import com.example.lab7.domain.model.AlertSettings
import com.example.lab7.domain.validation.SettingsValidator
import com.example.lab7.fakes.RecordingLogger
import java.io.File
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryImplTest {
    @get:Rule val folder = TemporaryFolder()
    private val logger = RecordingLogger()

    private fun TestScope.store(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
        scope = backgroundScope,
        produceFile = { File(folder.root, "settings.preferences_pb") },
    )

    @Test fun savesReadsAndResets() = runTest(UnconfinedTestDispatcher()) {
        val repo = SettingsRepositoryImpl(store(), SettingsValidator(), logger)
        assertEquals(AlertSettings(), repo.settings.first())
        val custom = AlertSettings(150f, 400f, 2_000, false, 0.9f, 20_000, false, 30_000)
        repo.save(custom)
        assertEquals(custom, repo.settings.first())
        repo.reset()
        assertEquals(AlertSettings(), repo.settings.first())
    }

    @Test fun invalidValuesAreNeverWrittenOrUsed() = runTest(UnconfinedTestDispatcher()) {
        val dataStore = store()
        val repo = SettingsRepositoryImpl(dataStore, SettingsValidator(), logger)
        assertTrue(runCatching { repo.save(AlertSettings(lampOnBelowLux = 500f, lampOffAtLux = 100f)) }.isFailure)
        dataStore.edit { it[SettingsKeys.LAMP_ON_BELOW] = 9_000f } // пошкоджене сховище: ON вище OFF
        assertEquals(AlertSettings(), repo.settings.first())
        assertTrue(logger.messages.any { "некоректні" in it })
    }

    @Test fun unreadableFileFallsBackToDefaults() = runTest {
        val broken = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = flow { throw IOException("disk error") }
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences = error("read only")
        }
        val repo = SettingsRepositoryImpl(broken, SettingsValidator(), logger)
        assertEquals(AlertSettings(), repo.settings.first())
        assertTrue(logger.errors.single().second is IOException)
    }
}
