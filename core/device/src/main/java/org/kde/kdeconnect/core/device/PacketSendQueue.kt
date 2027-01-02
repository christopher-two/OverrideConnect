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

/** Sends the packets of a device one by one, in the order in which they were added, while it's connected. */
internal class PacketSendQueue(
    private val scope: CoroutineScope,
    private val send: (NetworkPacket, SendPacketStatusCallback) -> Unit,
) {
    private val channel = Channel<QueuedPacket>(Channel.UNLIMITED)

    @Volatile
    private var job: Job? = null

    /** Does nothing if it has already started. */
    fun start() {
        val unsent = synchronized(this) {
            if (job != null) return
            // Packets that raced with stop() could still be in the channel, don't send them now
            drain().also {
                job = scope.launch {
                    for ((np, callback) in channel) {
                        send(np, callback)
                    }
                }
            }
        }
        fail(unsent)
    }

    /** What is still in the queue fails. */
    fun stop() {
        val unsent = synchronized(this) {
            job?.cancel(CancellationException("Device disconnected"))
            job = null
            drain()
        }
        fail(unsent)
    }

    fun add(packet: QueuedPacket) {
        if (job == null) {
            fail(listOf(packet))
        } else {
            channel.trySend(packet)
        }
    }

    private fun drain(): List<QueuedPacket> = buildList {
        while (true) {
            add(channel.tryReceive().getOrNull() ?: break)
        }
    }

    private fun fail(unsent: List<QueuedPacket>) {
        unsent.forEach { (np, callback) ->
            np.payload?.close()
            callback.onFailure(IOException("Device disconnected, packet ${np.type} not sent"))
        }
    }
}
