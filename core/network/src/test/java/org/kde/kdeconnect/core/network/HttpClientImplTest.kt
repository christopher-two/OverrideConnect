/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.network

import com.sun.net.httpserver.HttpServer
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.http.HttpStatusCode
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.robolectric.RobolectricTestRunner

/** With Robolectric, as OkHttp looks for Android when it starts. */
@RunWith(RobolectricTestRunner::class)
class HttpClientImplTest {

    private val requests = CopyOnWriteArrayList<String>()
    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/") { exchange ->
            requests += "${exchange.requestURI.rawQuery} ${exchange.requestHeaders.getFirst("User-Agent")}"
            val body = "canción".toByteArray()
            exchange.sendResponseHeaders(if (exchange.requestURI.path == "/missing") 404 else 200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        start()
    }
    private val address = "http://127.0.0.1:${server.address.port}"
    private val client = HttpClientImpl(OkHttp.create(), AppDispatchers())

    @After
    fun cleanup() = server.stop(0)

    private fun answering(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        HttpClientImpl(MockEngine { respond(body, status) }, AppDispatchers())

    @Test
    fun theAddressAndTheHeadersArriveAsTheyAre() = runTest {
        val reply = client.get("$address/search?name=a+b%26c%C3%A9&empty=", mapOf("User-Agent" to "test/1.0"))

        assertEquals(HttpReply(200, "canción"), reply)
        assertEquals(listOf("name=a+b%26c%C3%A9&empty= test/1.0"), requests)
    }

    @Test
    fun theBodyOfAFailureIsNotRead() = runTest {
        assertEquals(HttpReply(404, ""), client.get("$address/missing"))
    }

    @Test
    fun aServerThatCannotBeReachedIsAnIOException() {
        server.stop(0)
        assertThrows(IOException::class.java) { runTest { client.get(address) } }
    }

    @Test
    fun anAnswerThatIsTooLargeIsRefused() {
        assertThrows(IOException::class.java) { runTest { answering("x".repeat(2_000_001)).get("https://a.b") } }
    }

    @Test
    fun aLargeFileIsReadUntilWhatIsNeeded() = runTest {
        val file = "first\n" + "x".repeat(5_000_000)
        assertEquals("first", answering(file).read("https://a.b") { it.bufferedReader().readLine() })
    }

    @Test
    fun aFileThatIsNotThereIsAnIOException() {
        val client = answering("", HttpStatusCode.NotFound)
        assertThrows(IOException::class.java) { runTest { client.read("https://a.b") { it.read() } } }
    }
}
