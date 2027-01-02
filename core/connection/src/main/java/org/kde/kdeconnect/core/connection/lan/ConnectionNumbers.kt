/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import kotlin.random.Random

/**
 * When two devices connect to each other at the same time, each can see a different socket as the newest and close
 * the other. To avoid it, both keep the connection with the highest number. In each connection, both devices send a
 * random number higher than the one of the connection they are using, if any, and the highest of the two is the
 * number of the new connection. This way a connection started later always has a higher number. The desktop and
 * iOS apps must follow the same rules.
 *
 * Connections have no number (0) if the other device doesn't support this. In that case we use the newest.
 */
internal object ConnectionNumbers {
    const val MAX: Long = (1L shl 53) - 1 // Larger integers aren't exact in JSON
    const val MAX_STEP: Long = 1L shl 31

    /** A random number higher than [current], or 0 if it would be too large. */
    fun generate(current: Long): Long {
        val number = current + Random.nextLong(1, MAX_STEP + 1)
        return if (number <= MAX) number else 0
    }

    /** The number of a connection given the ones sent by each device, or 0 if any of them isn't valid. */
    fun combine(sent: Long, received: Long): Long =
        if (sent <= 0 || received !in 1..MAX) 0 else maxOf(sent, received)

    /** Whether a new connection has to be closed instead of replacing the current one. */
    fun shouldKeepCurrent(current: Long, new: Long): Boolean = new != 0L && current > new
}
