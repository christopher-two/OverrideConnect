/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.gestures

import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.remoteinput.domain.model.PointerAcceleration

class PointerAcceleratorTest {

    /** Moves the finger [step] px every 16 ms and returns pointer px per finger px. */
    private fun gain(acceleration: PointerAcceleration, step: Float): Float {
        val accelerator = PointerAccelerator(acceleration)
        var moved = 0f
        for (i in 0 until 40) {
            moved += accelerator.accelerate(step, 0f, i * 16L).x
        }
        return moved / (step * 40)
    }

    @Test
    fun slowFingerStillMovesThePointer() {
        assertTrue(gain(PointerAcceleration.Medium, 1f) >= 0.55f)
    }

    @Test
    fun fastSwipeIsCapped() {
        assertTrue(gain(PointerAcceleration.Medium, 100f) <= 1.5f)
        assertTrue(gain(PointerAcceleration.Stronger, 100f) <= 2.0f)
    }

    @Test
    fun strongerProfilesStillAccelerateMore() {
        assertTrue(gain(PointerAcceleration.Stronger, 100f) > gain(PointerAcceleration.Medium, 100f))
        assertTrue(gain(PointerAcceleration.Medium, 100f) > gain(PointerAcceleration.Weaker, 100f))
    }
}
