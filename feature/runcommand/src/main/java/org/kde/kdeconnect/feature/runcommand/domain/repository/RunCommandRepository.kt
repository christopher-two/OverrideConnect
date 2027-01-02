/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands

interface RunCommandRepository {

    /** Emits null if the device is gone or can't run commands. */
    fun observeCommands(deviceId: String): Flow<RemoteCommands?>

    fun run(deviceId: String, commandKey: String)

    fun runFromLink(deviceId: String, commandKey: String): CommandLinkResult

    fun stop(deviceId: String)

    fun clearOutput(deviceId: String)

    /** Asks the other device to show where its commands are added. */
    fun openSetup(deviceId: String)
}
