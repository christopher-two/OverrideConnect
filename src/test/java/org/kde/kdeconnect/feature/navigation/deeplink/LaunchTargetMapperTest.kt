/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.deeplink

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.core.device.ToolScreen

class LaunchTargetMapperTest {

    private fun targetFor(request: LaunchRequest) = launchTargetFor(request) { it == "known" }

    @Test
    fun opensAKnownDevice() =
        assertEquals(LaunchTarget.Device("known"), targetFor(LaunchRequest(deviceId = "known")))

    @Test
    fun aDeviceThatIsGoneLeadsToTheList() =
        assertEquals(LaunchTarget.Devices, targetFor(LaunchRequest(deviceId = "gone")))

    @Test
    fun opensAToolOfTheDevice() {
        val player = LaunchRequest(deviceId = "known", tool = ToolScreen.Player, playerName = "VLC")
        assertEquals(LaunchTarget.Tool("known", ToolScreen.Player, "VLC"), targetFor(player))
        assertEquals(LaunchTarget.Devices, targetFor(player.copy(deviceId = "gone")))
    }

    @Test
    fun opensTheSettingsOfAPlugin() {
        val settings = LaunchRequest(deviceId = "known", pluginKey = "SharePlugin")
        assertEquals(LaunchTarget.PluginSettings("known", "SharePlugin"), targetFor(settings))
        assertEquals(LaunchTarget.Devices, targetFor(settings.copy(deviceId = "gone")))
    }

    @Test
    fun rejectingThePairingLeadsToTheList() =
        assertEquals(LaunchTarget.Devices, targetFor(LaunchRequest(deviceId = "known", rejectsPairing = true)))

    @Test
    fun theListCanBeAskedFor() = assertEquals(
        LaunchTarget.Devices,
        targetFor(LaunchRequest(deviceId = "known", asksForDeviceList = true)),
    )

    @Test
    fun aPlainLaunchAsksForNothing() = assertNull(targetFor(LaunchRequest()))
}
