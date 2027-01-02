/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.media.testShow

class ShowTest {

    private val show = testShow(
        Season(0, 2), Season(1, 8), Season(2, 8), Season(3, 8), Season(4, 8),
        lastAired = 3 to 8,
    )

    @Test
    fun onlyShownEpisodesAreStillToWatch() {
        assertEquals(3 to 11, show.remainingEpisodes(2, 5))
        assertEquals(0 to 0, show.remainingEpisodes(3, 8))
        assertEquals(3 to 19, show.copy(lastAired = null).remainingEpisodes(2, 5))
    }
}
