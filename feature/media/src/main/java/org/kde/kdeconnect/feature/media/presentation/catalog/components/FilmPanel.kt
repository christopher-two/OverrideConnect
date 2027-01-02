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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.presentation.catalog.RecommendedFilm
import org.kde.kdeconnect.feature.media.presentation.format.filmMeta
import org.kde.kdeconnect.feature.media.presentation.format.formatRating

/**
 * A recommended film, with what can be done about it.
 *
 * @param onOpenThere null if the other device can't open pages
 */
@Composable
internal fun FilmPanel(recommended: RecommendedFilm, onOpenThere: (() -> Unit)?, onShare: () -> Unit) {
    val film = recommended.film
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = SpacingTokens.xs, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FilmHeader(recommended)
        if (film.overview.isNotEmpty()) {
            Text(text = film.overview, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
        }
        Spacer(Modifier.height(SpacingTokens.sm))
        if (onOpenThere != null) {
            Button(
                onClick = onOpenThere,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                ButtonContent(AppIcons.Laptop, stringResource(R.string.mpris_catalog_open_on_computer))
            }
        }
        FilledTonalButton(
            onClick = onShare,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            ButtonContent(AppIcons.Share, stringResource(UiR.string.share))
        }
        if (onOpenThere != null) {
            Text(
                text = stringResource(R.string.mpris_catalog_open_note),
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun FilmHeader(recommended: RecommendedFilm) {
    val film = recommended.film
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(SpacingTokens.md)) {
        CatalogImage(
            picture = film.image,
            width = 342,
            modifier = Modifier
                .size(width = 118.dp, height = 176.dp)
                .clip(ShapeTokens.standard),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm)) {
            Text(
                text = film.name,
                style = typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onSurface,
            )
            Text(
                text = filmMeta(film, hasRating = false),
                style = typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurfaceVariant,
            )
            film.rating?.let {
                Text(
                    text = formatRating(it),
                    modifier = Modifier
                        .background(colors.secondaryContainer, ShapeTokens.pill)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    style = typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.onSecondaryContainer,
                )
            }
            Text(
                text = stringResource(R.string.mpris_catalog_because, recommended.because),
                style = typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = colors.primary,
            )
        }
    }
}

@Composable
private fun ButtonContent(icon: ImageVector, text: String) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
    Text(text, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(start = SpacingTokens.sm))
}
