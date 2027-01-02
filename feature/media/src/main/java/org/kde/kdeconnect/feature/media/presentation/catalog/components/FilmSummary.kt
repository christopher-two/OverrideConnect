/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.presentation.format.filmMeta

@Composable
internal fun FilmSummary(film: Film, hasMeta: Boolean = true) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (hasMeta) CatalogText(filmMeta(film), typography.bodySmall, colors.onSurfaceVariant, FontWeight.Bold)
        if (film.overview.isNotEmpty()) {
            CatalogText(film.overview, typography.bodyMedium, colors.onSurface, FontWeight.Medium, maxLines = 3)
        }
    }
}
