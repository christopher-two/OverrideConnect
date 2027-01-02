/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket

/** The connections in use, as there can only be one for each device even if both ends start one at once. */
internal class BluetoothSockets {
    private val sockets = mutableMapOf<BluetoothDevice, BluetoothSocket>()

    @Synchronized
    operator fun contains(device: BluetoothDevice): Boolean = device in sockets

    /** Returns false, and doesn't keep it, if the device already has one. */
    @Synchronized
    fun add(device: BluetoothDevice, socket: BluetoothSocket): Boolean {
        if (device in sockets) return false
        sockets[device] = socket
        return true
    }

    @Synchronized
    fun remove(device: BluetoothDevice) {
        sockets.remove(device)
    }

    /** Only if it's still the one in use, so we don't drop the socket of an existing link. */
    @Synchronized
    fun remove(device: BluetoothDevice, socket: BluetoothSocket) {
        if (sockets[device] == socket) sockets.remove(device)
    }
}
