/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.plugins.runcommand.CommandInfo
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin

class ConnectedDevicesTest {

    private val laptop = FakeDevice("laptop", isPaired = true).apply { isConnected.value = true }

    @Test
    fun onlyCountsThePairedOnesThatAreConnected() {
        val away = FakeDevice("away", isPaired = true)
        val stranger = FakeDevice("stranger").apply { isConnected.value = true }

        assertEquals(
            listOf(ConnectedDevice("laptop", "laptop", hasCommands = false)),
            FakeDeviceRepository(laptop, away, stranger).getConnectedDevices(),
        )
    }

    @Test
    fun tellsWhenTheCommandsArrive() = runTest(UnconfinedTestDispatcher()) {
        var commands = emptyList<CommandInfo>()
        val plugin = mockk<RunCommandPlugin> {
            every { pluginKey } returns "runcommand"
            every { commandList } answers { commands }
        }
        laptop.setPlugins(plugin)
        val updates = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            FakeDeviceRepository(laptop).observeConnectedDevices().collect { updates += it.single().hasCommands }
        }

        laptop.notifyPluginsChanged() // Nothing that the notification shows
        commands = listOf(CommandInfo("1", "Lock", "loginctl lock-session"))
        laptop.notifyPluginsChanged()

        assertEquals(listOf(false, true), updates)
    }
}
