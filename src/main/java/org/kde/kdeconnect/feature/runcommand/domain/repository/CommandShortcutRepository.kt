/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.repository

import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand

interface CommandShortcutRepository {

    val isSupported: Boolean

    /** Asks the launcher to put a shortcut to [command] on the home screen. */
    fun pin(deviceId: String, command: RemoteCommand)
}
