/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogImage
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogText
import org.kde.kdeconnect.feature.media.presentation.format.episodeLine
import org.kde.kdeconnect.feature.media.presentation.format.filmMeta
import org.kde.kdeconnect.feature.media.presentation.format.seriesMeta
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.video.VideoUi

/** On wide screens, the poster beside the name and the position bar. */
@Composable
internal fun InfoRow(
    video: VideoUi,
    position: () -> Long,
    info: MediaInfo,
    onAction: (PlayerAction) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        CatalogImage(
            picture = when (info) {
                is MediaInfo.Series -> info.show.image
                is MediaInfo.Movie -> info.film.image
            },
            width = 342,
            modifier = Modifier
                .size(width = 88.dp, height = 132.dp)
                .clip(ShapeTokens.tile),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SpacingTokens.xs)) {
            when (info) {
                is MediaInfo.Series -> {
                    CatalogText(info.show.name, typography.headlineMedium, colors.onSurface, FontWeight.ExtraBold)
                    CatalogText(episodeLine(info), typography.bodyLarge, colors.onSurface, FontWeight.Bold)
                    CatalogText(seriesMeta(info, ending = video.source), typography.bodySmall, colors.onSurfaceVariant)
                }
                is MediaInfo.Movie -> {
                    CatalogText(info.film.name, typography.headlineMedium, colors.onSurface, FontWeight.ExtraBold)
                    CatalogText(filmMeta(info.film), typography.bodySmall, colors.onSurfaceVariant)
                }
            }
            VideoSeekBar(video, position, onAction)
        }
    }
}
