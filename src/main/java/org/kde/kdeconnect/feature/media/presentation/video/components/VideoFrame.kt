/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** The picture, as wide as it can be without growing taller than [maxHeight]. */
@Composable
internal fun ColumnScope.VideoFrame(
    video: VideoUi,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    maxHeight: Dp,
    corner: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        Modifier
            .align(Alignment.CenterHorizontally)
            .widthIn(max = maxHeight.coerceAtLeast(160.dp) * 16 / 9)
            .fillMaxWidth()
            .aspectRatio(16f / 9f),
    ) {
        VideoGlow(
            picture = video.picture,
            alpha = if (video.isPlaying) 0.55f else 0.3f,
            modifier = Modifier.fillMaxSize(),
        )
        VideoStage(
            video = video,
            position = position,
            onAction = onAction,
            corner = corner,
            modifier = modifier.fillMaxSize(),
        )
    }
}
