/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackPositionTest {

    @Test
    fun movesOnAtItsRateOnlyWhilePlaying() {
        val playing = PlaybackPosition(reportedMs = 10_000, reportedAtMs = 500, rate = 2.0, isPlaying = true)
        assertEquals(12_000, playing.at(1_500))
        assertEquals(10_000, playing.copy(isPlaying = false).at(1_500))
    }

    @Test
    fun neverGoesBackBeforeItWasReported() {
        assertEquals(10_000, PlaybackPosition(10_000, reportedAtMs = 500, rate = 1.0, isPlaying = true).at(100))
    }
}
