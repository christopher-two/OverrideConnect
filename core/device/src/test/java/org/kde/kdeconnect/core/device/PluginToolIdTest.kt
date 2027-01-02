/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.PluginUiMenuEntry
import org.kde.kdeconnect.core.testing.FakeDevice

class PluginToolIdTest {

    private val done = mutableListOf<String>()
    private fun action(name: String) = PluginToolTarget.Action { done += name }
    private val fake = FakeDevice("a").apply {
        setPlugins(
            mockk<Plugin> {
                every { pluginKey } returns "MousePadPlugin"
                every { getUiButtons() } returns listOf(
                    PluginUiButton("Touchpad", action("touchpad")),
                    PluginUiButton("Remote", action("remote")),
                )
                every { getUiMenuEntries() } returns listOf(PluginUiMenuEntry("Entry", action("entry")))
            }
        )
    }

    @Test
    fun findsWhatItNames() {
        listOf(
            PluginToolId.ofButton("MousePadPlugin", 1),
            PluginToolId.ofMenuEntry("MousePadPlugin", 0),
            PluginToolId.ofButton("MousePadPlugin", 0),
        ).forEach { (PluginToolId.find(fake.device, it) as PluginToolTarget.Action).run() }
        assertEquals(listOf("remote", "entry", "touchpad"), done)
    }

    @Test
    fun findsNothingIfItIsNoLongerOffered() {
        assertNull(PluginToolId.find(fake.device, PluginToolId.ofButton("MousePadPlugin", 2)))
        assertNull(PluginToolId.find(fake.device, PluginToolId.ofButton("SharePlugin", 0)))
        assertNull(PluginToolId.find(fake.device, "nonsense"))
    }
}
