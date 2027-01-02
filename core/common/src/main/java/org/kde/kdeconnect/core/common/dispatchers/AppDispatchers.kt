/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.dispatchers

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

/**
 * The dispatchers of the app, injected so that tests can control them.
 *
 * [connections] is for the loops that read from a socket, which keep a thread busy for as long as the
 * connection lasts. With a few dozens of devices on the network they would use up [io], and nothing else
 * could run on it. A limited view of [Dispatchers.IO] has threads of its own.
 */
class AppDispatchers(
    val main: CoroutineDispatcher = Dispatchers.Main,
    val io: CoroutineDispatcher = Dispatchers.IO,
    val connections: CoroutineDispatcher = Dispatchers.IO.limitedParallelism(MAX_CONNECTION_THREADS),
) {
    private companion object {
        const val MAX_CONNECTION_THREADS = 256
    }
}
