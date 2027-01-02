/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.Film

/** Films like the one that is on. */
@Composable
internal fun RecommendedRow(films: List<Film>, onOpen: (Film) -> Unit) {
    if (films.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            CatalogText(
                text = stringResource(R.string.mpris_catalog_recommended),
                style = typography.titleMedium,
                color = colors.onSurface,
                fontWeight = FontWeight.ExtraBold,
            )
            CatalogText(
                text = stringResource(R.string.mpris_catalog_recommended_why),
                style = typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (film in films) RecommendedItem(film, onClick = { onOpen(film) })
        }
    }
}

@Composable
private fun RecommendedItem(film: Film, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .width(98.dp)
            // Rounder, the corner would cut into the year
            .clip(ShapeTokens.compact)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = film.name }
    ) {
        CatalogImage(
            picture = film.image,
            width = 185,
            modifier = Modifier
                .size(width = 98.dp, height = 122.dp)
                .clip(ShapeTokens.tile),
        )
        CatalogText(
            text = film.name,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 6.dp),
        )
        film.year?.let { CatalogText(it, MaterialTheme.typography.labelSmall, colors.onSurfaceVariant) }
    }
}
