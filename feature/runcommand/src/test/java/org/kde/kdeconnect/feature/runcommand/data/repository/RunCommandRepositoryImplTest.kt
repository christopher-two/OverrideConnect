/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.data.repository

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputLine
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputStatus
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.plugins.runcommand.CommandInfo
import org.kde.kdeconnect.plugins.runcommand.CommandList
import org.kde.kdeconnect.plugins.runcommand.RunCommandOutput
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin
import org.kde.kdeconnect.plugins.runcommand.RunCommandStatus

class RunCommandRepositoryImplTest {

    private val fake = FakeDevice("a")
    private val commandList = CommandList(listOf(CommandInfo("1", "Lock", "lock")), canAddCommand = true)
    private val runCommandPlugin = mockk<RunCommandPlugin>(relaxed = true) {
        every { pluginKey } returns "RunCommandPlugin"
        every { device } returns fake.device
        every { commandListFlow } returns MutableStateFlow(this@RunCommandRepositoryImplTest.commandList)
        every { outputFlow } returns MutableStateFlow(listOf(RunCommandOutput(RunCommandStatus.COMMAND_FAILED, "$ lock", 1)))
        every { isRunningFlow } returns flowOf(false)
    }
    private val repository = RunCommandRepositoryImpl(FakeDeviceRepository(fake))

    private fun canShowOutput(value: Boolean) = every { fake.device.canSendPacketType(any()) } returns value

    @Test
    fun readsTheCommandsAndTheirOutput() = runTest {
        fake.setPlugins(runCommandPlugin)
        canShowOutput(true)
        val commands = repository.observeCommands("a").first()!!
        assertEquals(listOf(RemoteCommand("1", "Lock", "lock")), commands.commands)
        assertEquals(listOf(CommandOutputLine(CommandOutputStatus.Failed, "$ lock")), commands.output)
        assertTrue(commands.canAddCommand)
    }

    @Test
    fun hidesTheOutputThatTheOtherDeviceNeverFinishes() = runTest {
        fake.setPlugins(runCommandPlugin)
        canShowOutput(false)
        assertEquals(emptyList<CommandOutputLine>(), repository.observeCommands("a").first()!!.output)
    }

    @Test
    fun hasNothingWithoutThePlugin() = runTest {
        assertNull(repository.observeCommands("a").first())
        assertNull(repository.observeCommands("gone").first())
    }

    @Test
    fun tellsWhyALinkCannotRun() {
        assertEquals(CommandLinkResult.UnknownDevice, repository.runFromLink("gone", "1"))
        fake.isPaired = false
        assertEquals(CommandLinkResult.NotPaired, repository.runFromLink("a", "1"))
        fake.isPaired = true
        fake.isConnected.value = false
        assertEquals(CommandLinkResult.NotReachable, repository.runFromLink("a", "1"))
        fake.isConnected.value = true
        assertEquals(CommandLinkResult.PluginDisabled, repository.runFromLink("a", "1"))
        fake.setPlugins(runCommandPlugin)
        assertEquals(CommandLinkResult.Done, repository.runFromLink("a", "1"))
        verify(exactly = 1) { runCommandPlugin.runCommand("1") }
    }
}
