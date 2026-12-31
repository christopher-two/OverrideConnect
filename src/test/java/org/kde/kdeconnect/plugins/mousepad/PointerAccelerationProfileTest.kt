/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import org.junit.Assert.assertTrue
import org.junit.Test

class PointerAccelerationProfileTest {

    /** Moves the finger [step] px every 16 ms and returns pointer px per finger px. */
    private fun gain(profileName: String, step: Float): Float {
        val profile = PointerAccelerationProfileFactory.getProfileWithName(profileName)
        val delta = PointerAccelerationProfile.MouseDelta()
        var moved = 0f
        for (i in 0 until 40) {
            profile.touchMoved(step, 0f, i * 16L)
            profile.commitAcceleratedMouseDelta(delta)
            moved += delta.x
        }
        return moved / (step * 40)
    }

    @Test
    fun slowFingerStillMovesThePointer() {
        assertTrue(gain("medium", 1f) >= 0.55f)
    }

    @Test
    fun fastSwipeIsCapped() {
        assertTrue(gain("medium", 100f) <= 1.5f)
        assertTrue(gain("stronger", 100f) <= 2.0f)
    }

    @Test
    fun strongerProfilesStillAccelerateMore() {
        assertTrue(gain("stronger", 100f) > gain("medium", 100f))
        assertTrue(gain("medium", 100f) > gain("weaker", 100f))
    }
}
