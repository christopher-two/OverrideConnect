/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.findmyphone

import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.plugins.findmyphone.FindMyPhonePlugin.Companion.PACKET_TYPE_FINDMYPHONE_REQUEST

class FindMyPhonePluginTest {

    private val plugin = FindMyPhonePlugin(mockk(), mockk(), mockk())

    @Test
    fun testSupportedPacketTypes() {
        val supportedTypes = plugin.supportedPacketTypes
        assertEquals(1, supportedTypes.size)
        assertEquals(PACKET_TYPE_FINDMYPHONE_REQUEST, supportedTypes[0])
    }

    @Test
    fun testOutgoingPacketTypesIsEmpty() {
        assertTrue(plugin.outgoingPacketTypes.isEmpty())
    }

    @Test
    fun testHasSettings() {
        assertTrue(plugin.hasSettings)
    }
}
