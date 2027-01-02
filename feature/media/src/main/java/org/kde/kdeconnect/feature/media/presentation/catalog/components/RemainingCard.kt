/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo

/** How many episodes are still to watch, with a mark for each one of the season. */
@Composable
internal fun RemainingCard(info: MediaInfo.Series, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onPrimaryContainer
    val typography = MaterialTheme.typography
    val (inSeason, inSeries) = info.show.remainingEpisodes(info.season, info.episode)
    Column(
        modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, ShapeTokens.prominent)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        CatalogText(
            text = stringResource(R.string.mpris_catalog_left).uppercase(),
            style = typography.labelMedium,
            color = color,
            fontWeight = FontWeight.ExtraBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
            Text(
                text = inSeason.toString(),
                style = typography.displaySmall,
                fontWeight = FontWeight.Black,
                color = color,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = stringResource(R.string.mpris_catalog_left_detail, inSeries),
                style = typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color,
                modifier = Modifier.alignByBaseline(),
            )
        }
        if (info.episodes.size <= MAX_MARKS) EpisodeMarks(info, Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun EpisodeMarks(info: MediaInfo.Series, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier
            .fillMaxWidth()
            .height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (episode in info.episodes) {
            val color = when {
                episode.number < info.episode -> colors.onPrimaryContainer
                episode.number == info.episode -> colors.primary
                else -> colors.onPrimaryContainer.copy(alpha = 0.28f)
            }
            Box(
                Modifier
                    .weight(1f)
                    .height(if (episode.number == info.episode) 12.dp else 8.dp)
                    .background(color, ShapeTokens.pill)
            )
        }
    }
}

/** More episodes than this don't get a mark each. */
private const val MAX_MARKS = 30
