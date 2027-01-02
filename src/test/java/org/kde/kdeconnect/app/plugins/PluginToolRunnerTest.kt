/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.plugins

import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.core.device.PluginToolId
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository

class PluginToolRunnerTest {

    private var pings = 0
    private val fake = FakeDevice("a").apply {
        setPlugins(
            mockk<Plugin> {
                every { pluginKey } returns "PingPlugin"
                every { getUiButtons() } returns listOf(
                    PluginUiButton("Open", PluginToolTarget.Screen(ToolScreen.RunCommand)),
                    PluginUiButton("Ping", PluginToolTarget.Action { pings++ }),
                )
                every { getUiMenuEntries() } returns emptyList()
            }
        )
    }
    private val runner = PluginToolRunner(FakeDeviceRepository(fake))

    @Test
    fun tellsWhichScreenToOpen() {
        assertEquals(ToolScreen.RunCommand, runner.run("a", PluginToolId.ofButton("PingPlugin", 0)))
        assertEquals(0, pings)
    }

    @Test
    fun doesWhatNeedsNoScreen() {
        assertNull(runner.run("a", PluginToolId.ofButton("PingPlugin", 1)))
        assertEquals(1, pings)
    }

    @Test
    fun ignoresWhatIsGone() {
        assertNull(runner.run("a", PluginToolId.ofButton("PingPlugin", 2)))
        assertNull(runner.run("b", PluginToolId.ofButton("PingPlugin", 0)))
    }
}
