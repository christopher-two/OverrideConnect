/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.navigation.routes.RouteApp

class RootNavigatorTest {

    private val navigator = RootNavigator()
    private val player = RouteApp.Player("a", "VLC")

    @Test
    fun theFirstScreenStays() {
        assertFalse(navigator.back())
        assertEquals(RouteApp.Main, navigator.currentRoute)
    }

    @Test
    fun opensOnTopAndGoesBack() {
        navigator.navigateTo(player)
        navigator.navigateTo(player)
        assertEquals(listOf(RouteApp.Main, player), navigator.backStack.value)
        assertTrue(navigator.back())
        assertEquals(RouteApp.Main, navigator.currentRoute)
    }

    @Test
    fun replacingLeavesASingleScreen() {
        navigator.navigateTo(player)
        navigator.replaceWith(RouteApp.Main)
        assertEquals(listOf(RouteApp.Main), navigator.backStack.value)
    }

    @Test(expected = IllegalArgumentException::class)
    fun cannotBeEmpty() {
        navigator.restore(emptyList())
    }
}
