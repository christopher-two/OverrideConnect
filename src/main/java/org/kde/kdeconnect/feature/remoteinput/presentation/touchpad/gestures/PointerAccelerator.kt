/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

import java.util.ArrayDeque
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.truncate
import org.kde.kdeconnect.feature.remoteinput.domain.model.PointerAcceleration

/**
 * Makes the pointer go further the faster the finger is: pointer = finger * (speed ^ exponent).
 * It's similar to the polynomial profile of the X.org server.
 */
class PointerAccelerator(private val acceleration: PointerAcceleration) {

    private class Movement(val distance: Float, val time: Long)

    private val history = ArrayDeque<Movement>()
    private var pendingX = 0f
    private var pendingY = 0f

    /** Where the pointer goes when the finger moves by [dx] and [dy]. */
    fun accelerate(dx: Float, dy: Float, time: Long): PointerDelta {
        if (acceleration == PointerAcceleration.None) return PointerDelta(dx, dy)

        val factor = factorAt(time)
        pendingX += dx * factor
        pendingY += dy * factor
        history.addFirst(Movement(hypot(dx, dy), time))
        if (history.size > MAX_HISTORY) history.removeLast()

        // The other device only takes whole pixels: the rest is kept, so that slow movements are smooth
        val delta = PointerDelta(truncate(pendingX), truncate(pendingY))
        pendingX -= delta.x
        pendingY -= delta.y
        return delta
    }

    /**
     * It has limits: without them, a slow finger barely moves the pointer and a quick swipe throws it several screens
     * away.
     */
    private fun factorAt(time: Long): Float {
        val maxFactor = 1f + acceleration.exponent / 2
        return (speedAt(time) / REFERENCE_SPEED).pow(acceleration.exponent).coerceIn(MIN_FACTOR, maxFactor)
    }

    /** In pixels per second. */
    private fun speedAt(time: Long): Float {
        val recent = history.takeWhile { time - it.time <= FRESH_MS }
        val elapsed = time - (recent.lastOrNull()?.time ?: return 0f)
        return if (elapsed == 0L) 0f else recent.sumOf { it.distance.toDouble() }.toFloat() / (elapsed / 1000f)
    }

    private companion object {
        const val MAX_HISTORY = 32

        /** More of it makes the speed less noisy, but later to change. */
        const val FRESH_MS = 150L

        /** The speed at which the pointer goes as far as the finger. */
        const val REFERENCE_SPEED = 600f
        const val MIN_FACTOR = 0.6f
    }
}
