/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.commands.components

import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand

private val iconsByKeyword: List<Pair<List<String>, ImageVector>> = listOf(
    listOf("lock") to AppIcons.Lock,
    listOf("screenshot", "spectacle", "screen") to AppIcons.Monitor,
    listOf("backup", "rsync", "sync") to AppIcons.Upload,
    listOf("code", "project", "editor") to AppIcons.Code,
    listOf("volume", "mute", "audio") to AppIcons.VolumeUp,
    listOf("music", "media", "song") to AppIcons.MusicNote,
    listOf("http", "web", "browser") to AppIcons.Language,
    listOf("keyboard", "type") to AppIcons.Keyboard,
)

/** Guessed from the name and the text of the command, or else a terminal. */
val RemoteCommand.icon: ImageVector
    get() {
        val text = "$name $command".lowercase()
        return iconsByKeyword.firstOrNull { (words, _) -> words.any { it in text } }?.second ?: AppIcons.Terminal
    }
