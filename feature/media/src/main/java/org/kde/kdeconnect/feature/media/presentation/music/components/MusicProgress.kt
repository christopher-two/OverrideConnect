/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music.components

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.presentation.format.formatTime
import org.kde.kdeconnect.feature.media.presentation.player.components.SeekSection
import org.kde.kdeconnect.feature.media.presentation.player.components.TimeLabel

/** Tapping the total time switches it to the time left. */
@Composable
internal fun MusicProgress(
    player: Player,
    position: () -> Long,
    dragged: Long?,
    onDrag: (Long?) -> Unit,
    onSeek: (Long) -> Unit,
) {
    var showsRemaining by rememberSaveable { mutableStateOf(false) }
    SeekSection(
        position = position,
        lengthMs = player.lengthMs,
        isPlaying = player.isPlaying,
        dragged = dragged,
        onDrag = onDrag,
        onSeek = onSeek,
    ) { elapsed ->
        TimeLabel(
            text = if (showsRemaining) "-" + formatTime(player.lengthMs - elapsed) else formatTime(player.lengthMs),
            modifier = Modifier.clickable { showsRemaining = !showsRemaining },
        )
    }
}
