/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands

import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommands

data class RunCommandState(
    /** Null until it's read. */
    val commands: RemoteCommands? = null,
    /** The command has been running for long enough to want to stop it. */
    val canStop: Boolean = false,
    val canPinCommands: Boolean = false,
    /** The other device is showing where to add the command. */
    val isSetupExplained: Boolean = false,
)
