/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import androidx.annotation.WorkerThread
import java.net.InetAddress
import java.net.UnknownHostException
import org.kde.kdeconnect.core.connection.DeviceHost

/** The addresses of the hosts that the user added by hand. */
internal class CustomDeviceAddresses {

    @Volatile
    var addresses = emptyList<InetAddress>()
        private set

    operator fun contains(address: InetAddress) = address in addresses

    /** Looks up [hosts] again, as their addresses change from one network to another. */
    @WorkerThread
    fun update(hosts: List<DeviceHost>) {
        addresses = hosts.flatMap(::resolve)
    }

    private fun resolve(host: DeviceHost): List<InetAddress> = try {
        InetAddress.getAllByName(host.value).toList()
    } catch (_: UnknownHostException) {
        emptyList() // It may be known in another network
    } catch (_: SecurityException) {
        emptyList() // Without permission to use the network
    }
}
