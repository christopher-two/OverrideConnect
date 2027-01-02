/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.SeekSection
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** @param hasWaves false to keep it still even while it plays */
@Composable
internal fun VideoSeekBar(
    video: VideoUi,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    hasWaves: Boolean = true,
) {
    if (!video.canSeek) return
    var dragged by remember { mutableStateOf<Long?>(null) }
    SeekSection(
        position = position,
        lengthMs = video.lengthMs,
        isPlaying = video.isPlaying && hasWaves,
        dragged = dragged,
        onDrag = { dragged = it },
        onSeek = { onAction(PlayerAction.Send(PlayerCommand.SeekTo(it))) },
    )
}
