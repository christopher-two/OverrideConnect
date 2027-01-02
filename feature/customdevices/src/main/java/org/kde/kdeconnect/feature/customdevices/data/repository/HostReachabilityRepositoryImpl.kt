/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.data.repository

import android.util.Log
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.repository.HostReachabilityRepository
import java.net.InetAddress
import kotlin.time.measureTimedValue

class HostReachabilityRepositoryImpl : HostReachabilityRepository {

    override fun ping(host: DeviceHost): Long? = try {
        val address = InetAddress.getByName(host.value)
        val (isReachable, duration) = measureTimedValue { address.isReachable(TIMEOUT_MILLIS) }
        duration.inWholeMilliseconds.takeIf { isReachable }
    } catch (e: Exception) {
        Log.i(TAG, "Could not ping $host", e)
        null
    }

    private companion object {
        const val TAG = "HostReachability"
        const val TIMEOUT_MILLIS = 3_000
    }
}
