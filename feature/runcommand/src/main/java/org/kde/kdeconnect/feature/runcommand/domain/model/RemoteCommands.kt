/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.model

import org.kde.kdeconnect.core.device.DeviceStatus

data class RemoteCommands(
    val device: DeviceStatus,
    val commands: List<RemoteCommand>,
    val canAddCommand: Boolean,
    /** Empty as well if the other device never tells what its commands write. */
    val output: List<CommandOutputLine>,
    val isRunning: Boolean,
)
