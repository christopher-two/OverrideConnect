/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.adaptive

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationLayoutPolicyTest {

    @Test
    fun aPhoneIsCompactUpright() =
        assertEquals(NavigationLayout.Compact, navigationLayoutFor(411.dp, 891.dp))

    @Test
    fun aPhoneIsWideOnItsSide() =
        assertEquals(NavigationLayout.Wide(264.dp), navigationLayoutFor(891.dp, 411.dp))

    @Test
    fun aTabletUprightIsCompact() =
        assertEquals(NavigationLayout.Compact, navigationLayoutFor(800.dp, 1280.dp))

    @Test
    fun aRoomyWindowGetsAWiderPanel() =
        assertEquals(NavigationLayout.Wide(320.dp), navigationLayoutFor(1280.dp, 800.dp))

    @Test
    fun theLimitsAreWide() {
        assertEquals(NavigationLayout.Wide(264.dp), navigationLayoutFor(600.dp, 600.dp))
        assertEquals(NavigationLayout.Compact, navigationLayoutFor(599.dp, 400.dp))
        assertEquals(NavigationLayout.Wide(320.dp), navigationLayoutFor(1200.dp, 800.dp))
    }
}
