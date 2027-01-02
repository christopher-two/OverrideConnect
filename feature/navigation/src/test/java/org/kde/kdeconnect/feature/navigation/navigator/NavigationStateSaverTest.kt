/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.navigator

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.navigation.routes.MainTab
import org.kde.kdeconnect.feature.navigation.routes.RouteApp
import org.kde.kdeconnect.feature.navigation.routes.RouteMain

class NavigationStateSaverTest {

    private val root = RootNavigator()
    private val main = MainNavigator()
    private val saver = NavigationStateSaver(root, main)

    @Test
    fun anotherProcessGetsEveryStackBack() {
        main.navigateTo(RouteMain.Device("a"))
        main.selectTab(MainTab.Settings)
        main.navigateTo(RouteMain.CustomDevices)
        root.navigateTo(RouteApp.Player("a", "VLC"))

        val otherRoot = RootNavigator()
        val otherMain = MainNavigator()
        NavigationStateSaver(otherRoot, otherMain).restore(saver.save())

        assertEquals(root.backStack.value, otherRoot.backStack.value)
        assertEquals(main.state.value, otherMain.state.value)
    }

    @Test
    fun whatCannotBeReadIsIgnored() {
        main.navigateTo(RouteMain.Device("a"))
        listOf("", "{}", """{"root":[],"main":{}}""", """{"root":[{"type":"gone"}],"main":{}}""").forEach {
            saver.restore(it)
            assertEquals(RouteMain.Device("a"), main.state.value.currentRoute)
            assertEquals(RouteApp.Main, root.currentRoute)
        }
    }
}
