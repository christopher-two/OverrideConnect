/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import java.util.concurrent.ConcurrentHashMap
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import org.kde.kdeconnect.core.common.time.ElapsedRealtimeSource

/** Tells apart those who try to connect again too soon, by [K]: their address or their device id. */
internal class ConnectionRateLimiter<K : Any>(private val timeSource: TimeSource = ElapsedRealtimeSource) {

    private val lastAttempts = ConcurrentHashMap<K, TimeMark>()

    /** Whether an attempt was counted too recently to accept another one. Doesn't count as one. */
    fun isRecent(key: K): Boolean {
        val last = lastAttempts[key]
        return last != null && last.elapsedNow() < DelayBetweenAttempts
    }

    /** Counts as an attempt, unless it's too early for another one. */
    fun isTooSoon(key: K): Boolean {
        if (isRecent(key)) {
            return true
        }
        lastAttempts[key] = timeSource.markNow()
        if (lastAttempts.size > MAX_ENTRIES) {
            lastAttempts.entries.removeIf { it.value.elapsedNow() > DelayBetweenAttempts }
        }
        return false
    }

    private companion object {
        val DelayBetweenAttempts = 1.seconds
        const val MAX_ENTRIES = 255
    }
}
