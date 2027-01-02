/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

class MainNavigatorTest {

    private val navigator = MainNavigator()
    private val currentRoute get() = navigator.state.value.currentRoute

    @Test
    fun startsAtTheDevicesWithNowhereToGoBack() {
        assertEquals(RouteMain.Devices, currentRoute)
        assertFalse(navigator.back())
        assertEquals(RouteMain.Devices, currentRoute)
    }

    @Test
    fun goesBackInOrder() {
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.navigateTo(RouteMain.PluginList("a"))
        assertTrue(navigator.back())
        assertEquals(RouteMain.Device("a"), currentRoute)
        assertTrue(navigator.back())
        assertEquals(RouteMain.Devices, currentRoute)
    }

    @Test
    fun aDoubleTapOpensTheScreenOnce() {
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.navigateTo(RouteMain.Device("a"))
        assertEquals(listOf(RouteMain.Devices, RouteMain.Device("a")), navigator.state.value.stackOf(MainTab.Devices))
    }

    @Test
    fun eachTabKeepsItsStack() {
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.selectTab(MainTab.Settings)
        navigator.navigateTo(RouteMain.TrustedNetworks)
        navigator.selectTab(MainTab.Devices)
        assertEquals(RouteMain.Device("a"), currentRoute)
        navigator.selectTab(MainTab.Settings)
        assertEquals(RouteMain.TrustedNetworks, currentRoute)
    }

    @Test
    fun choosingTheActiveTabGoesToItsRoot() {
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.selectTab(MainTab.Devices)
        assertEquals(RouteMain.Devices, currentRoute)
    }

    @Test
    fun theRootOfAnotherTabGoesBackToTheDevicesAsTheyWereLeft() {
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.selectTab(MainTab.About)
        assertTrue(navigator.back())
        assertEquals(RouteMain.Device("a"), currentRoute)
    }

    @Test
    fun replacingATabDropsWhatItHad() {
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.navigateTo(RouteMain.PluginList("a"))
        navigator.selectTab(MainTab.Settings)
        navigator.replaceTab(MainTab.Devices, RouteMain.Device("b"))
        assertEquals(listOf(RouteMain.Devices, RouteMain.Device("b")), navigator.state.value.stackOf(MainTab.Devices))
        assertEquals(MainTab.Devices, navigator.state.value.currentTab)
    }

    @Test
    fun knowsTheOpenDeviceFromAnyTab() {
        assertNull(navigator.state.value.selectedDeviceId)
        navigator.navigateTo(RouteMain.Device("a"))
        navigator.navigateTo(RouteMain.PluginList("a"))
        navigator.selectTab(MainTab.Settings)
        assertEquals("a", navigator.state.value.selectedDeviceId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun aTabCannotBeLeftWithoutItsRoot() {
        MainNavigationState(stacks = mapOf(MainTab.Devices to emptyList()))
    }
}
