/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.link

import org.kde.kdeconnect.feature.runcommand.domain.model.CommandLinkResult

data class CommandLinkState(
    /** Why the command didn't run. Null while it's being tried. */
    val failure: CommandLinkResult? = null,
)
