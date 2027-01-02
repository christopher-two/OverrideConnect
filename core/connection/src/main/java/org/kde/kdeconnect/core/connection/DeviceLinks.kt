/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import android.net.Network

/** The links to the devices, of every kind. They are only looked for while it's started. */
class DeviceLinks(
    private val providers: List<BaseLinkProvider>,
    connectionReceiver: ConnectionReceiver,
) {
    var isStarted = false
        @Synchronized get
        private set

    init {
        providers.forEach { it.addConnectionReceiver(connectionReceiver) }
    }

    @Synchronized
    fun start() {
        if (isStarted) return
        providers.forEach(BaseLinkProvider::onStart)
        isStarted = true
    }

    @Synchronized
    fun stop() {
        if (!isStarted) return
        isStarted = false
        providers.forEach(BaseLinkProvider::onStop)
    }

    /** Looks for devices again, in [network] or, if it's null, in all of them. Does nothing if it isn't started. */
    @Synchronized
    fun refresh(network: Network? = null) {
        if (!isStarted) return
        providers.forEach { it.onNetworkChange(network) }
    }
}
