/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.catalog.components.SeriesHeader
import org.kde.kdeconnect.feature.media.presentation.catalog.components.rememberCatalogPicture
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** A series' poster and episode where the picture would be, still answering to the same gestures. */
@Composable
internal fun SeriesPicture(
    video: VideoUi,
    position: () -> Long,
    onAction: (PlayerAction) -> Unit,
    info: MediaInfo.Series,
    posterWidth: Dp,
    posterModifier: Modifier = Modifier,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(posterWidth * 1.5f)
    ) {
        VideoGlow(rememberCatalogPicture(info.show.image, 342), alpha = 0.3f, modifier = Modifier.fillMaxSize())
        VideoStage(
            video = video,
            position = position,
            onAction = onAction,
            isFramed = false,
            modifier = Modifier.fillMaxSize(),
        ) { SeriesHeader(info, posterWidth, posterModifier) }
    }
}
