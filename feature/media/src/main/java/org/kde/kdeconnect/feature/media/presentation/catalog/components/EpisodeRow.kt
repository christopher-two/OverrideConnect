/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.presentation.format.formatMinutes

/**
 * A row of an episode list, joined with its neighbours.
 *
 * @param isMarked whether the current one is labelled as the one being watched
 * @param onClick null if it can't be chosen
 */
@Composable
internal fun EpisodeRow(
    episode: Episode,
    index: Int,
    count: Int,
    isCurrent: Boolean,
    isWatched: Boolean,
    isMarked: Boolean,
    onClick: (() -> Unit)?,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val content = if (isCurrent) colors.onSecondaryContainer else colors.onSurface
    Row(
        Modifier
            .fillMaxWidth()
            .clip(segmentShape(index, count))
            .background(if (isCurrent) colors.secondaryContainer else colors.surfaceContainer)
            .then(if (onClick == null) Modifier else Modifier.clickable(onClick = onClick))
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CatalogText(
            text = episode.number.toString(),
            style = typography.titleMedium,
            color = colors.primary,
            fontWeight = FontWeight.Black,
            modifier = Modifier.width(28.dp),
        )
        Column(Modifier.weight(1f)) {
            CatalogText(episode.name, typography.bodyLarge, content, FontWeight.Bold)
            episode.minutes?.let { CatalogText(formatMinutes(it), typography.bodySmall, colors.onSurfaceVariant) }
        }
        if (isWatched) {
            Icon(
                imageVector = AppIcons.Check,
                contentDescription = stringResource(R.string.mpris_catalog_watched),
                modifier = Modifier.size(20.dp),
                tint = colors.primary,
            )
        }
        if (isCurrent && isMarked) {
            CatalogText(
                text = stringResource(R.string.mpris_catalog_watching).uppercase(),
                style = typography.labelSmall,
                color = colors.primary,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
