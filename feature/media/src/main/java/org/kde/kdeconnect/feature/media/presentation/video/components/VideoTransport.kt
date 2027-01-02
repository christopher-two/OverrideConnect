/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.TransportGroup
import org.kde.kdeconnect.feature.media.presentation.player.components.TransportSide
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi
import org.kde.kdeconnect.feature.media.presentation.video.stepAction

/** Play, with a jump back and a jump forward on its sides. */
@Composable
internal fun VideoTransport(video: VideoUi, onAction: (PlayerAction) -> Unit, modifier: Modifier = Modifier) {
    val back = TransportSide(
        label = stringResource(R.string.mpris_step_back, video.stepSeconds),
        isEnabled = true,
        onClick = { onAction(video.stepAction(isForward = false)) },
    ) { StepGlyph(video.stepSeconds, isForward = false) }
    val forward = TransportSide(
        label = stringResource(R.string.mpris_step_forward, video.stepSeconds),
        isEnabled = true,
        onClick = { onAction(video.stepAction(isForward = true)) },
    ) { StepGlyph(video.stepSeconds, isForward = true) }
    TransportGroup(
        isPlaying = video.isPlaying,
        isPlayEnabled = video.canPlayPause,
        onPlayPause = { onAction(PlayerAction.Send(PlayerCommand.PlayPause)) },
        previous = back.takeIf { video.canSeek },
        next = forward.takeIf { video.canSeek },
        hasRoundSides = true,
        modifier = modifier,
    )
}
