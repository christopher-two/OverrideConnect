/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import java.io.IOException
import java.io.InputStream
import org.kde.kdeconnect.core.network.HttpClient
import org.kde.kdeconnect.core.network.HttpReply

class FakeHttpClient(private val answer: (url: String) -> HttpReply) : HttpClient {
    override suspend fun get(url: String, headers: Map<String, String>): HttpReply = answer(url)

    override suspend fun <T> read(url: String, block: (InputStream) -> T): T {
        val reply = answer(url)
        if (!reply.isOk) throw IOException("HTTP ${reply.code}")
        return block(reply.body.byteInputStream())
    }
}
