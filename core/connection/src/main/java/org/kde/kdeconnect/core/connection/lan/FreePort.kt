/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import java.io.IOException
import java.net.ServerSocket

private const val TAG = "KDE/LanLink"

/** Opens the first port that is free between [minPort] and the last one of the protocol. */
@Throws(IOException::class)
internal fun openServerSocketOnFreePort(minPort: Int): ServerSocket {
    var port = minPort
    while (true) {
        try {
            return ServerSocket(port).also { Log.i(TAG, "Using port $port") }
        } catch (e: IOException) {
            port++
            if (port > LanPorts.MAX) {
                Log.e(TAG, "No ports available")
                throw e
            }
        }
    }
}
