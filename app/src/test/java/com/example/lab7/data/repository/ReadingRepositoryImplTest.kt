package com.example.lab7.data.repository

import com.example.lab7.data.remote.RetrofitFactory
import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.Reading
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingRepositoryImplTest {
    private fun reading(id: String, event: String? = null) =
        Reading(sampleId = id, timestamp = id.hashCode().toLong(), rawLux = 400f, lux = 400f, lightClass = null, confidence = null, event = event)

    private fun api(url: String, level: HttpLoggingInterceptor.Level = HttpLoggingInterceptor.Level.NONE, log: MutableList<String> = mutableListOf()) =
        RetrofitFactory.create(url, level) { log += it }

    @Test fun recordIsSyncedOnlyAfterMatchingAcknowledgement() = runTest {
        MockWebServer().use { server ->
            server.start()
            val dao = InMemoryReadingDao()
            val httpLog = mutableListOf<String>()
            val repo = ReadingRepositoryImpl(dao, api(server.url("/").toString(), HttpLoggingInterceptor.Level.BASIC, httpLog), "device-1")
            repo.save(reading("a"))
            repo.save(reading("b"))
            assertEquals(2, repo.pendingCount.first())

            server.enqueue(MockResponse().setBody("{\"id\":1,\"sampleId\":\"a\"}"))
            server.enqueue(MockResponse().setBody("{\"id\":2,\"sampleId\":\"wrong\"}"))
            assertTrue(runCatching { repo.syncPending() }.exceptionOrNull() is IllegalStateException)
            assertEquals(listOf(true, false), dao.rows.value.map { it.synced })
            assertTrue(httpLog.any { "POST" in it })

            val request = server.takeRequest().body.readUtf8()
            assertTrue("\"deviceId\":\"device-1\"" in request && "\"sampleId\":\"a\"" in request)

            server.enqueue(MockResponse().setResponseCode(503))
            assertEquals(503, (runCatching { repo.syncPending() }.exceptionOrNull() as ServerUnavailableException).code)
            server.enqueue(MockResponse().setBody("{\"id\":2,\"sampleId\":\"b\"}"))
            assertEquals(1, repo.syncPending())
            assertTrue(dao.rows.value.all { it.synced })
        }
    }

    @Test fun unreachableServerBecomesConnectionException() = runTest {
        val repo = ReadingRepositoryImpl(InMemoryReadingDao(), api("http://127.0.0.1:1/"), "d")
        repo.save(reading("x"))
        assertTrue(runCatching { repo.syncPending() }.exceptionOrNull() is ConnectionException)
    }

    @Test fun malformedJsonIsTechnicalError() = runTest {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setBody("{oops"))
            val repo = ReadingRepositoryImpl(InMemoryReadingDao(), api(server.url("/").toString()), "d")
            repo.save(reading("x"))
            val error = runCatching { repo.syncPending() }.exceptionOrNull()
            assertTrue("$error", error != null && error !is ConnectionException)
        }
    }

    @Test fun duplicatesIgnoredFlowsSplitAndOldSyncedRowsTrimmed() = runTest {
        val dao = InMemoryReadingDao()
        val repo = ReadingRepositoryImpl(dao, api("http://127.0.0.1:1/"), "d", keepRecords = 10)
        repo.save(reading("same"))
        repo.save(reading("same"))
        assertEquals(1, dao.rows.value.size)
        repo.save(reading("ev", event = "Лампа ON"))
        assertEquals(listOf("same"), repo.measurements(10).first().map { it.sampleId })
        assertEquals(listOf("ev"), repo.events(10).first().map { it.sampleId })
        assertEquals("ev", repo.latest(1).first().single().sampleId)

        dao.markSynced(dao.rows.value.map { it.sampleId })
        repeat(98) { repo.save(reading("r$it")) }
        assertEquals(1, dao.trims)
        assertTrue(dao.rows.value.size < 100)
    }
}
