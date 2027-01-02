/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.systemvolume

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/** Emits once at the start, and again each time an output changes, comes or goes. */
fun SystemVolumePlugin.observeSinks(): Flow<Unit> = callbackFlow {
    val updateListener = object : SinkUpdateListener {
        override fun updateSink(sink: Sink) {
            trySend(Unit)
        }
    }
    val listener = object : SinkListener {
        override fun sinksChanged() {
            sinks.forEach { it.addListener(updateListener) }
            trySend(Unit)
        }
    }
    addSinkListener(listener)
    listener.sinksChanged()
    awaitClose {
        removeSinkListener(listener)
        sinks.forEach { it.removeListener(updateListener) }
    }
}.conflate()
