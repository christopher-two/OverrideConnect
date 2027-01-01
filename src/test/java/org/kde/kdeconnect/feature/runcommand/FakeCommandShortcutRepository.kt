/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand

import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandShortcutRepository

class FakeCommandShortcutRepository(override val isSupported: Boolean = true) : CommandShortcutRepository {

    val pinned = mutableListOf<RemoteCommand>()

    override fun pin(deviceId: String, command: RemoteCommand) {
        pinned += command
    }
}
