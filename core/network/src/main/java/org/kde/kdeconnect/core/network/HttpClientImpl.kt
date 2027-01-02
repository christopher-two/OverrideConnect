/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.network

import io.ktor.client.HttpClient as KtorClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.header
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpStatusCode
import io.ktor.utils.io.jvm.javaio.toInputStream
import io.ktor.utils.io.readRemaining
import java.io.IOException
import java.io.InputStream
import kotlinx.coroutines.withContext
import kotlinx.io.readByteArray
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers

/** @param engine who makes the connections, for the tests to answer without a network */
class HttpClientImpl(engine: HttpClientEngine, private val dispatchers: AppDispatchers) : HttpClient {

    private val client by lazy {
        KtorClient(engine) {
            install(HttpTimeout) {
                connectTimeoutMillis = TIMEOUT_MS
                socketTimeoutMillis = TIMEOUT_MS
            }
        }
    }

    override suspend fun get(url: String, headers: Map<String, String>): HttpReply = withContext(dispatchers.io) {
        client.prepareGet(url) { headers.forEach { (name, value) -> header(name, value) } }.execute { response ->
            HttpReply(response.status.value, if (response.status == HttpStatusCode.OK) response.readText() else "")
        }
    }

    override suspend fun <T> read(url: String, block: (InputStream) -> T): T = withContext(dispatchers.io) {
        client.prepareGet(url).execute { response ->
            if (response.status != HttpStatusCode.OK) throw IOException("HTTP ${response.status.value}")
            response.bodyAsChannel().toInputStream().use(block)
        }
    }

    private suspend fun HttpResponse.readText(): String {
        val body = bodyAsChannel().readRemaining(MAX_BYTES + 1).readByteArray()
        if (body.size > MAX_BYTES) throw IOException("Answer too large")
        return body.decodeToString()
    }

    private companion object {
        const val TIMEOUT_MS = 10_000L
        const val MAX_BYTES = 2_000_000L
    }
}
