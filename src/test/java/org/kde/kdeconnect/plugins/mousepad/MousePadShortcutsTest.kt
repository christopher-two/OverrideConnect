/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.robolectric.RobolectricTestRunner

/** The packets behind the three finger swipes. */
@RunWith(RobolectricTestRunner::class)
class MousePadShortcutsTest {

    private val sent = mutableListOf<NetworkPacket>()

    private val plugin = MousePadPlugin().apply {
        val device = mockk<Device>(relaxed = true)
        val packet = slot<NetworkPacket>()
        every { device.sendPacket(capture(packet)) } answers { sent.add(packet.captured) }
        setContext(ApplicationProvider.getApplicationContext<Context>(), device)
    }

    @Test
    fun swipesSendSuperShortcuts() {
        plugin.sendHome()
        plugin.sendShowDesktop()
        plugin.sendWorkspaceLeft()
        plugin.sendWorkspaceRight()

        assertTrue(sent.all { it.getBoolean("super") })
        // Special keys of the protocol: 20 Super, 8 Page Up, 9 Page Down
        assertEquals(20, sent[0].getInt("specialKey"))
        assertEquals("d", sent[1].getString("key"))
        assertEquals(8, sent[2].getInt("specialKey"))
        assertEquals(9, sent[3].getInt("specialKey"))
    }
}
