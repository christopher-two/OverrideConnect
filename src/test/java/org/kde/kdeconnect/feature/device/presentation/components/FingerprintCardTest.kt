/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation.components

import org.junit.Assert.assertEquals
import org.junit.Test

class FingerprintCardTest {
    @Test
    fun putsEightBytesInEachLine() {
        assertEquals("", splitFingerprint(""))
        assertEquals("aa:bb", splitFingerprint("aa:bb:"))
        assertEquals("0:1:2:3:4:5:6:7\n8:9", splitFingerprint((0..9).joinToString(":")))
    }
}
