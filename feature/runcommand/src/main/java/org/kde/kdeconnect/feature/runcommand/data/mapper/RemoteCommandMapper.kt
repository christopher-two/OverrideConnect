/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.data.mapper

import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputLine
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandOutputStatus
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.plugins.runcommand.CommandInfo
import org.kde.kdeconnect.plugins.runcommand.RunCommandOutput
import org.kde.kdeconnect.plugins.runcommand.RunCommandStatus

fun CommandInfo.toRemoteCommand() = RemoteCommand(key = key, name = name, command = command)

fun RunCommandOutput.toCommandOutputLine() = CommandOutputLine(
    status = when (status) {
        RunCommandStatus.STDERR -> CommandOutputStatus.StandardError
        RunCommandStatus.STDOUT -> CommandOutputStatus.StandardOutput
        RunCommandStatus.COMMAND_RUNNING -> CommandOutputStatus.Running
        RunCommandStatus.COMMAND_SUCCESSFUL -> CommandOutputStatus.Successful
        RunCommandStatus.COMMAND_FAILED -> CommandOutputStatus.Failed
    },
    text = text,
)
