/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.network

import io.ktor.http.HttpStatusCode

data class HttpReply(val code: Int, val body: String) {
    val isOk: Boolean get() = code == HttpStatusCode.OK.value
    val isNotFound: Boolean get() = code == HttpStatusCode.NotFound.value
}
