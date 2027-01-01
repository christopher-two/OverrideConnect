/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about

import org.junit.Assert.assertEquals
import org.junit.Test

class TripleTapDetectorTest {

    private fun taps(vararg millis: Long): List<Boolean> = TripleTapDetector().let { millis.map(it::onTap) }

    @Test
    fun needsThreeFastTaps() {
        assertEquals(listOf(false, false, true), taps(1000, 1200, 1500))
        assertEquals(listOf(false, false, false), taps(1000, 1200, 1501))
    }

    @Test
    fun aSlowTapStartsAgain() {
        assertEquals(listOf(false, false, false, true), taps(0, 900, 1000, 1100))
    }

    @Test
    fun startsAgainOnceItHappens() {
        assertEquals(listOf(false, false, true, false, false, true), taps(0, 10, 20, 30, 40, 50))
    }
}
