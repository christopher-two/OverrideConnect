/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaSiteTest {

    @Test
    fun namesTheSite() {
        assertEquals("YouTube", MediaSite.of("https://m.youtube.com/watch?v=1")?.siteName)
        assertNull(MediaSite.of("file:///a.mp4"))
    }

    @Test
    fun onlyThePagesThatPlaySomethingCount() {
        assertEquals(MediaSite.Netflix, MediaSite.of("https://www.netflix.com/watch/1"))
        assertNull(MediaSite.of("https://www.netflix.com/browse"))
    }
}
