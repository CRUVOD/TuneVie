package com.example.tunevie.service

import com.example.tunevie.data.settings.SettingsRepository
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetSocketAddress
import java.time.LocalDate

class ApiProviderTest {
    @Test
    fun getLibraryParsesServerDate() = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/api/library") { exchange ->
            val body = """
                {"songs":[{"id":"1","title":"Song","artist":"Artist","album":"Album",
                "genre":"Genre","durationMs":1000,"year":2024,"bpm":120,
                "checksum":"abc","fileSize":123,"dateAdded":"2024-02-29"}]}
            """.trimIndent().toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        server.start()
        try {
            val baseUrl = "http://127.0.0.1:${server.address.port}/"
            val settings = object : SettingsRepository {
                override val apiBaseUrl: Flow<String> = flowOf(baseUrl)
                override val playCountThreshold: Flow<Float> = flowOf(0f)
                override suspend fun setApiBaseUrl(url: String) = Unit
                override suspend fun setPlayCountThreshold(threshold: Float) = Unit
                override suspend fun currentApiBaseUrl(): String = baseUrl
            }

            val library = ApiProvider(settings).api().getLibrary()

            assertEquals(LocalDate.of(2024, 2, 29), library.songs.single().dateAdded)
        } finally {
            server.stop(0)
        }
    }
}
