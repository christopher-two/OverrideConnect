/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.device.deviceDetails
import org.kde.kdeconnect.feature.device.nowPlaying
import org.kde.kdeconnect.feature.device.tool

class DeviceStateTest {

    @Test
    fun theMediaToolGivesWayToWhatIsPlaying() {
        val tools = listOf(tool(PluginKeys.SHARE), tool(PluginKeys.MPRIS))
        assertEquals(tools, DeviceState(deviceDetails(tools = tools)).tools)
        assertEquals(
            listOf(tool(PluginKeys.SHARE)),
            DeviceState(deviceDetails(tools = tools, nowPlaying = nowPlaying())).tools,
        )
    }

    @Test
    fun theMenuHasOnlyWhatCanBeDone() {
        assertFalse(DeviceState().hasMenu)
        assertFalse(DeviceState(deviceDetails(isReachable = false, pairState = PairState.NotPaired)).hasMenu)

        val connected = DeviceState(deviceDetails())
        assertTrue(connected.canOpenPluginList && connected.canShowEncryption && connected.canUnpair)
        assertFalse(connected.canCancelPairing)

        val outOfReach = DeviceState(deviceDetails(isReachable = false))
        assertTrue(outOfReach.canOpenPluginList && outOfReach.canUnpair)
        assertFalse(outOfReach.canShowEncryption)

        val pairing = DeviceState(deviceDetails(pairState = PairState.Requested))
        assertTrue(pairing.canCancelPairing)
        assertFalse(pairing.canUnpair)
    }
}
