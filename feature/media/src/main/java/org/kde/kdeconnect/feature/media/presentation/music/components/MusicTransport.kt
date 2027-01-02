/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.ui.R
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.TransportGroup
import org.kde.kdeconnect.feature.media.presentation.player.components.TransportSide

@Composable
internal fun MusicTransport(player: Player?, onAction: (PlayerAction) -> Unit) {
    val previous = TransportSide(
        label = stringResource(R.string.mpris_previous),
        isEnabled = player?.canGoPrevious == true,
        onClick = { onAction(PlayerAction.Send(PlayerCommand.Previous)) },
    ) { Icon(AppIcons.SkipPrevious, null, Modifier.size(30.dp)) }
    val next = TransportSide(
        label = stringResource(R.string.mpris_next),
        isEnabled = player?.canGoNext == true,
        onClick = { onAction(PlayerAction.Send(PlayerCommand.Next)) },
    ) { Icon(AppIcons.SkipNext, null, Modifier.size(30.dp)) }
    val hasSides = player == null || player.canGoPrevious || player.canGoNext
    TransportGroup(
        isPlaying = player?.isPlaying == true,
        isPlayEnabled = player?.canPlayPause == true,
        onPlayPause = { onAction(PlayerAction.Send(PlayerCommand.PlayPause)) },
        previous = previous.takeIf { hasSides },
        next = next.takeIf { hasSides },
    )
}
