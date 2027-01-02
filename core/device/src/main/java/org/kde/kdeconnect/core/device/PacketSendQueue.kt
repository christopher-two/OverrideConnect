/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback

/**
 * Sends the packets of a device one by one, in the order in which they were added, while it's connected.
 * [start], [stop] and [add] are not thread safe: the device holds a lock around them.
 */
internal class PacketSendQueue(
    private val scope: CoroutineScope,
    private val send: (NetworkPacket, SendPacketStatusCallback) -> Unit,
) {
    private val channel = Channel<QueuedPacket>(Channel.UNLIMITED)

    private var job: Job? = null

    /** Does nothing if it has already started. */
    fun start() {
        if (job != null) return
        job = scope.launch {
            for ((np, callback) in channel) {
                send(np, callback)
            }
        }
    }

    /** Returns what was still in the queue, which the caller has to [fail]. */
    fun stop(): List<QueuedPacket> {
        job?.cancel(CancellationException("Device disconnected"))
        job = null
        return drain()
    }

    /** Returns false if it isn't running, and then the caller has to [fail] the packet. */
    fun add(packet: QueuedPacket): Boolean = job != null && channel.trySend(packet).isSuccess

    private fun drain(): List<QueuedPacket> = buildList {
        while (true) {
            add(channel.tryReceive().getOrNull() ?: break)
        }
    }

    /** Not to be called while holding the lock, as it runs the callbacks of the packets. */
    fun fail(unsent: List<QueuedPacket>) {
        unsent.forEach { (np, callback) ->
            np.payload?.close()
            callback.onFailure(IOException("Device disconnected, packet ${np.type} not sent"))
        }
    }
}
