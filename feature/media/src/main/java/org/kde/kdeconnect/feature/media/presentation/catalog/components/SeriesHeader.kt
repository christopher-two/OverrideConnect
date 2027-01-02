/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.format.seriesMeta

/** The poster of the series with which episode this is, in the place of the video's picture. */
@Composable
internal fun SeriesHeader(info: MediaInfo.Series, posterWidth: Dp, posterModifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    // Short screens have a smaller poster, and less room beside it
    val isSmall = posterWidth < 120.dp
    val maxLines = if (isSmall) 1 else 2
    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
        CatalogImage(
            picture = info.show.image,
            width = 342,
            modifier = posterModifier
                .size(width = posterWidth, height = posterWidth * 1.5f)
                .clip(ShapeTokens.standard),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(if (isSmall) SpacingTokens.xs else 10.dp),
        ) {
            CatalogText(
                text = info.show.name,
                style = if (isSmall) typography.titleLarge else typography.headlineMedium,
                color = colors.onSurface,
                fontWeight = FontWeight.ExtraBold,
                maxLines = maxLines,
            )
            CatalogText(
                text = stringResource(R.string.mpris_catalog_episode, info.season, info.episode),
                style = typography.labelMedium,
                color = colors.onSecondaryContainer,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .background(colors.secondaryContainer, ShapeTokens.pill)
                    .padding(horizontal = 12.dp, vertical = SpacingTokens.xs),
            )
            info.current?.name?.let {
                CatalogText(it, typography.bodyLarge, colors.onSurface, FontWeight.Bold, maxLines = maxLines)
            }
            CatalogText(seriesMeta(info), typography.bodySmall, colors.onSurfaceVariant)
        }
    }
}
