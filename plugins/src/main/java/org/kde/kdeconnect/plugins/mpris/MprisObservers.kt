/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import java.util.UUID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate

/** Emits once at the start, and again each time a player changes, comes or goes. */
fun MprisPlugin.observePlayers(): Flow<Unit> = callbackFlow {
    val handlerId = UUID.randomUUID().toString()
    setPlayerStatusUpdatedHandler(handlerId) { trySend(Unit) }
    setPlayerListUpdatedHandler(handlerId) { trySend(Unit) }
    awaitClose {
        removePlayerStatusUpdatedHandler(handlerId)
        removePlayerListUpdatedHandler(handlerId)
    }
}.conflate()
