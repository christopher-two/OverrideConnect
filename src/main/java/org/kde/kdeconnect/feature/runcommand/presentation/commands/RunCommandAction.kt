/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands

import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand

sealed interface RunCommandAction {
    data class Run(val command: RemoteCommand) : RunCommandAction
    data class CopyLink(val command: RemoteCommand) : RunCommandAction
    data class AddToHomeScreen(val command: RemoteCommand) : RunCommandAction
    data object Stop : RunCommandAction
    data object ClearOutput : RunCommandAction
    data object AddCommand : RunCommandAction
    data object DismissSetup : RunCommandAction
}
