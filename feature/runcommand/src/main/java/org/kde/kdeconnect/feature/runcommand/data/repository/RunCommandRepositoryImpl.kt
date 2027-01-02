/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeStatus
import org.kde.kdeconnect.feature.runcommand.data.mapper.toCommandOutputLine
import org.kde.kdeconnect.feature.runcommand.data.mapper.toRemoteCommand
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands
import org.kde.kdeconnect.feature.runcommand.domain.repository.RunCommandRepository
import org.kde.kdeconnect.plugins.runcommand.RunCommandPlugin

class RunCommandRepositoryImpl(private val deviceRepository: DeviceRepository) : RunCommandRepository {

    override fun observeCommands(deviceId: String): Flow<RemoteCommands?> {
        val plugin = pluginOf(deviceId) ?: return flowOf(null)
        val canShowOutput = plugin.device.canSendPacketType(RunCommandPlugin.PACKET_TYPE_RUNCOMMAND_OUTPUT)
        return combine(
            plugin.device.observeStatus(),
            plugin.commandListFlow,
            plugin.outputFlow,
            plugin.isRunningFlow,
        ) { device, list, output, isRunning ->
            RemoteCommands(
                device = device,
                commands = list.commands.map { it.toRemoteCommand() },
                canAddCommand = list.canAddCommand,
                output = if (canShowOutput) output.map { it.toCommandOutputLine() } else emptyList(),
                isRunning = isRunning,
            )
        }
    }

    override fun run(deviceId: String, commandKey: String) {
        pluginOf(deviceId)?.runCommand(commandKey)
    }

    override fun runFromLink(deviceId: String, commandKey: String): CommandLinkResult {
        val device = deviceRepository.getDevice(deviceId) ?: return CommandLinkResult.UnknownDevice
        if (!device.isPaired) return CommandLinkResult.NotPaired
        if (!device.isReachable) return CommandLinkResult.NotReachable
        val plugin = device.getPlugin<RunCommandPlugin>() ?: return CommandLinkResult.PluginDisabled
        plugin.runCommand(commandKey)
        return CommandLinkResult.Done
    }

    override fun stop(deviceId: String) {
        pluginOf(deviceId)?.sendStop()
    }

    override fun clearOutput(deviceId: String) {
        pluginOf(deviceId)?.clearOutput()
    }

    override fun openSetup(deviceId: String) {
        pluginOf(deviceId)?.sendSetupPacket()
    }

    private fun pluginOf(deviceId: String): RunCommandPlugin? = deviceRepository.getPlugin(deviceId)
}
