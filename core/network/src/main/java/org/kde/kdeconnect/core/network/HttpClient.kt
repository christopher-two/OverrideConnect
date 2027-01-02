/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.network

import java.io.InputStream

interface HttpClient {

    /**
     * Asks for a small text, such as the answer of a web service. The body only comes if the answer is OK.
     * @throws java.io.IOException if it can't be reached, or answers too much
     */
    suspend fun get(url: String, headers: Map<String, String> = emptyMap()): HttpReply

    /**
     * For what is too big to have it whole in memory. What [block] doesn't read isn't downloaded.
     * @throws java.io.IOException if it can't be reached, or the answer isn't OK
     */
    suspend fun <T> read(url: String, block: (InputStream) -> T): T
}
