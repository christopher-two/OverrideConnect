/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands
import org.kde.kdeconnect.feature.runcommand.domain.repository.RunCommandRepository

class FakeRunCommandRepository(commands: RemoteCommands?) : RunCommandRepository {

    val commands = MutableStateFlow(commands)
    var linkResult = CommandLinkResult.Done
    val calls = mutableListOf<String>()

    override fun observeCommands(deviceId: String): Flow<RemoteCommands?> = commands

    override fun run(deviceId: String, commandKey: String) {
        calls += "run $commandKey"
    }

    override fun runFromLink(deviceId: String, commandKey: String): CommandLinkResult {
        calls += "link $deviceId $commandKey"
        return linkResult
    }

    override fun stop(deviceId: String) {
        calls += "stop"
    }

    override fun clearOutput(deviceId: String) {
        calls += "clear"
    }

    override fun openSetup(deviceId: String) {
        calls += "setup"
    }
}
