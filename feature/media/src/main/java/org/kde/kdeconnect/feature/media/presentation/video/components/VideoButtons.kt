/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.PlayerButton
import org.kde.kdeconnect.feature.media.presentation.player.components.PlayerButtonRow
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** The previous and next videos, the keys for the computer, and the cinema mode. */
@Composable
internal fun VideoButtons(video: VideoUi, onAction: (PlayerAction) -> Unit) {
    val previous = PlayerButton(AppIcons.SkipPrevious, stringResource(R.string.mpris_previous_video)) {
        onAction(PlayerAction.Send(PlayerCommand.Previous))
    }
    val next = PlayerButton(AppIcons.SkipNext, stringResource(R.string.mpris_next_video)) {
        onAction(PlayerAction.Send(PlayerCommand.Next))
    }
    val continueHere = PlayerButton(AppIcons.Phonelink, stringResource(R.string.mpris_open_url)) {
        onAction(PlayerAction.ContinueHere)
    }
    val cinema = PlayerButton(AppIcons.Bedtime, stringResource(R.string.mpris_cinema_mode)) {
        onAction(PlayerAction.SetCinema(true))
    }
    PlayerButtonRow(
        buttons = listOfNotNull(
            previous.takeIf { video.canGoPrevious },
            subtitlesButton(video, onAction).takeIf { video.canType },
            fullscreenButton(video, onAction).takeIf { video.canType },
            continueHere.takeIf { video.canContinueHere },
            cinema,
            next.takeIf { video.canGoNext },
        ),
        modifier = Modifier.height(52.dp),
        hasPillEnds = true,
    )
}

// These two show what was asked for from here, which a long press corrects

@Composable
private fun subtitlesButton(video: VideoUi, onAction: (PlayerAction) -> Unit) = PlayerButton(
    icon = AppIcons.ClosedCaption,
    label = stringResource(R.string.mpris_subtitles),
    isChecked = video.hasSubtitles,
    longClickLabel = stringResource(R.string.mpris_fix_mark),
    onLongClick = { onAction(PlayerAction.ToggleSubtitles(isTyped = false)) },
    onClick = { onAction(PlayerAction.ToggleSubtitles(isTyped = true)) },
)

@Composable
private fun fullscreenButton(video: VideoUi, onAction: (PlayerAction) -> Unit) = PlayerButton(
    icon = if (video.isFullscreen) AppIcons.FullscreenExit else AppIcons.Fullscreen,
    label = stringResource(if (video.isFullscreen) R.string.mpris_fullscreen_exit else R.string.mpris_fullscreen),
    isChecked = video.isFullscreen,
    longClickLabel = stringResource(R.string.mpris_fix_mark),
    onLongClick = { onAction(PlayerAction.ToggleFullscreen(isTyped = false)) },
    onClick = { onAction(PlayerAction.ToggleFullscreen(isTyped = true)) },
)
