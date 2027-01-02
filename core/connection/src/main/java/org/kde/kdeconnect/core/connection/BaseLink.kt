/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.connection

import android.content.Context
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.util.concurrent.CopyOnWriteArrayList
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback

abstract class BaseLink(
    protected val context: Context,
    val linkProvider: BaseLinkProvider
) {
    // A link can be disconnected, removing a receiver, while another thread is giving them a packet
    private val receivers = CopyOnWriteArrayList<PacketReceiver>()

    /* To be implemented by each link for pairing handlers */
    abstract val name: String

    abstract val deviceInfo: DeviceInfo

    val deviceId: String
        get() = this.deviceInfo.id

    fun addPacketReceiver(pr: PacketReceiver) {
        receivers.add(pr)
    }

    fun removePacketReceiver(pr: PacketReceiver) {
        if (!receivers.remove(pr)) {
            Log.w("BaseLink", "Tried to remove a packet receiver that wasn't registered")
        }
    }

    // Should be called from a background thread listening for packets
    fun packetReceived(np: NetworkPacket) {
        for (pr in receivers) {
            pr.onPacketReceived(np)
        }
    }

    open fun disconnect() {
        linkProvider.onConnectionLost(this)
    }

    // TO OVERRIDE, should be sync. If sendPayloadFromSameThread is false, it should only block to send the packet but start a separate thread to send the payload.
    // Implementations close the payload, except when returning NOT_SENT, so that another link can send it.
    @WorkerThread
    @Throws(IOException::class)
    abstract fun sendPacket(np: NetworkPacket, callback: SendPacketStatusCallback, sendPayloadFromSameThread: Boolean): SendResult
}
