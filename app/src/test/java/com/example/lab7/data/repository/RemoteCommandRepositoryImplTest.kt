package com.example.lab7.data.repository

import com.example.lab7.data.remote.RetrofitFactory
import com.example.lab7.domain.error.ConnectionException
import com.example.lab7.domain.error.ServerUnavailableException
import com.example.lab7.domain.model.RemoteCommand
import kotlinx.coroutines.test.runTest
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemoteCommandRepositoryImplTest {
    @Test fun parsesCommandAndClassifiesErrors() = runTest {
        MockWebServer().use { server ->
            val repo = RemoteCommandRepositoryImpl(RetrofitFactory.create(server.url("/").toString(), HttpLoggingInterceptor.Level.NONE) {})
            server.enqueue(MockResponse().setBody("{\"id\":3,\"completed\":false}"))
            assertEquals(RemoteCommand(3, false), repo.fetch())

            server.enqueue(MockResponse().setResponseCode(500))
            assertTrue(runCatching { repo.fetch() }.exceptionOrNull() is ServerUnavailableException)

            server.enqueue(MockResponse().setBody("{\"id\":-1,\"completed\":true}"))
            assertTrue(runCatching { repo.fetch() }.exceptionOrNull() is IllegalArgumentException)

            server.enqueue(MockResponse().setBody("not json"))
            val broken = runCatching { repo.fetch() }.exceptionOrNull()
            assertTrue("$broken", broken != null && broken !is ConnectionException)
        }
        val offline = RemoteCommandRepositoryImpl(RetrofitFactory.create("http://127.0.0.1:1/", HttpLoggingInterceptor.Level.NONE) {})
        assertTrue(runCatching { offline.fetch() }.exceptionOrNull() is ConnectionException)
    }
}
