/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands

sealed interface RunCommandEvent {
    /** The device is gone or can't run commands. */
    data object Close : RunCommandEvent
    data class CopyToClipboard(val link: String) : RunCommandEvent
}
