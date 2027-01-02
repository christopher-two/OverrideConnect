/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import org.junit.Assert.assertEquals
import org.junit.Test

class MmsThumbnailsTest {

    @Test
    fun anImageIsReducedAsLongAsItStillCoversTheThumbnail() {
        assertEquals(16, MmsThumbnails.sampleSizeFor(4000, 3000))
        assertEquals(2, MmsThumbnails.sampleSizeFor(200, 200))
        assertEquals(1, MmsThumbnails.sampleSizeFor(199, 4000))
        assertEquals(1, MmsThumbnails.sampleSizeFor(50, 50))
    }
}
