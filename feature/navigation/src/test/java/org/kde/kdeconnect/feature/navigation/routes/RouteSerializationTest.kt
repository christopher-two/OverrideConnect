/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.routes

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteSerializationTest {

    @Test
    fun windowRoutesKeepTheirArguments() {
        val routes = listOf(RouteApp.Main, RouteApp.Player("a_b", "VLC / \"1\""), RouteApp.EasterEgg)
        assertEquals(routes, Json.decodeFromString<List<RouteApp>>(Json.encodeToString(routes)))
    }

    @Test
    fun shellRoutesKeepTheirArguments() {
        val routes = listOf(
            RouteMain.Devices,
            RouteMain.Device("a_b"),
            RouteMain.PluginList("a_b"),
            RouteMain.PluginSettings("a_b", "MprisPlugin"),
            RouteMain.TrustedNetworks,
            RouteMain.CustomDevices,
            RouteMain.Settings,
            RouteMain.About,
            RouteMain.Licenses,
        )
        assertEquals(routes, Json.decodeFromString<List<RouteMain>>(Json.encodeToString(routes)))
    }
}
