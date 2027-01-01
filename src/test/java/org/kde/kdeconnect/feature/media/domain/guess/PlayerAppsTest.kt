/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerAppsTest {

    @Test
    fun subtitleKeyFollowsThePlayer() {
        assertEquals("v", subtitlesKeyOf("VLC media player"))
        assertEquals("c", subtitlesKeyOf("Chromium"))
    }
}
