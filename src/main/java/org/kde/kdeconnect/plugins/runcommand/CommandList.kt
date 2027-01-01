/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.runcommand

data class CommandList(
    val commands: List<CommandInfo> = emptyList(),
    /** Whether the other device lets us ask it for a new command. */
    val canAddCommand: Boolean = false,
)
