/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.controller

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.RootNavigator
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteApp
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

class NavigationControllerImplTest {

    private val root = RootNavigator()
    private val main = MainNavigator()
    private val controller = NavigationControllerImpl(root, main)
    private val currentRoute get() = main.state.value.currentRoute

    @Test
    fun backClosesWhatCoversTheShellFirst() {
        controller.showDevice("a")
        controller.showPlayer("a", "VLC")
        assertTrue(controller.back())
        assertEquals(RouteApp.Main, root.currentRoute)
        assertEquals(RouteMain.Device("a"), currentRoute)
        assertTrue(controller.back())
        assertEquals(RouteMain.Devices, currentRoute)
        assertFalse(controller.back())
    }

    @Test
    fun openingAScreenOfTheShellUncoversIt() {
        controller.showPlayer("a", "VLC")
        controller.showDevice("b")
        assertEquals(listOf<RouteApp>(RouteApp.Main), root.backStack.value)
        assertEquals(RouteMain.Device("b"), currentRoute)
    }

    @Test
    fun aDeviceAlwaysHasTheListBehind() {
        controller.showDevice("a")
        controller.showPluginList("a")
        controller.selectTab(MainTab.Settings)
        controller.showDevice("b")
        assertTrue(controller.back())
        assertEquals(RouteMain.Devices, currentRoute)
    }

    @Test
    fun secondaryScreensStayInTheTabThatOpenedThem() {
        controller.showTrustedNetworks()
        assertEquals(MainTab.Devices, main.state.value.currentTab)
        controller.selectTab(MainTab.Settings)
        controller.showTrustedNetworks()
        assertTrue(controller.back())
        assertEquals(RouteMain.Settings, currentRoute)
    }

    @Test
    fun theSettingsOfAPluginHaveTheListBehind() {
        controller.showDevice("a")
        controller.showPluginList("a")
        controller.showPluginSettings("a", "MprisPlugin")
        assertTrue(controller.back())
        assertEquals(RouteMain.PluginList("a"), currentRoute)
    }
}
