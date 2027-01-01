/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.PlayerSheet
import org.kde.kdeconnect.feature.media.presentation.player.components.VolumeRow
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

@Composable
internal fun VideoVolume(video: VideoUi, onAction: (PlayerAction) -> Unit) {
    if (video.volume == null && !video.hasOutputs) return
    VolumeRow(
        volume = video.volume,
        onVolumeChange = { onAction(PlayerAction.Send(PlayerCommand.SetVolume(it))) },
        onOpenOutputs = { onAction(PlayerAction.OpenSheet(PlayerSheet.Outputs)) }.takeIf { video.hasOutputs },
        modifier = Modifier.height(44.dp),
    )
}
