/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.media.domain.model.MediaTitle

class MediaTitleCleanerTest {

    @Test
    fun fileNamesBecomeTitles() {
        assertEquals(
            MediaTitle("El último verano", "2024", "1080p · MKV", isFile = true),
            cleanTitle("El.último.verano.2024.1080p.WEB-DL.x264.mkv"),
        )
        assertEquals(
            MediaTitle("2001 A Space Odyssey", "1968", "MP4", isFile = true),
            cleanTitle("2001 A Space Odyssey (1968).mp4"),
        )
        assertEquals(
            MediaTitle("A show S01E02", null, "720p · MKV", isFile = true),
            cleanTitle("A_show_S01E02_720p.mkv"),
        )
    }

    @Test
    fun otherTitlesStayAsTheyAre() {
        assertEquals(MediaTitle("What happened in 2020. Part 1"), cleanTitle("What happened in 2020. Part 1"))
    }
}
