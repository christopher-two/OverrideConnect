/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.model

/** What came of running the command that a link points to. */
enum class CommandLinkResult {
    Done,
    UnknownDevice,
    NotPaired,
    NotReachable,
    PluginDisabled,
}
