/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.model

enum class CommandOutputStatus {
    Running,
    Successful,
    Failed,
    StandardOutput,
    StandardError;

    /** Whether the line is the command itself, and not what it wrote. */
    val isCommand: Boolean
        get() = this == Running || this == Successful || this == Failed
}
