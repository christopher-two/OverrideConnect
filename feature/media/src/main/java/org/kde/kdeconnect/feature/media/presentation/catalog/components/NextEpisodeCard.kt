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
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.format.formatMinutes

/**
 * The episode after this one.
 *
 * @param onAdvance moves on to it. Only for a series whose episode the user chose by hand
 */
@Composable
internal fun NextEpisodeCard(info: MediaInfo.Series, onAdvance: (() -> Unit)?) {
    val next = info.next ?: return
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val advance = stringResource(R.string.mpris_catalog_advance)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(ShapeTokens.standard)
            .background(colors.surfaceContainer)
            .then(if (onAdvance == null) Modifier else Modifier.clickable(onClickLabel = advance, onClick = onAdvance))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CatalogImage(
            picture = next.still ?: info.show.image,
            width = 300,
            modifier = Modifier
                .size(width = 104.dp, height = 60.dp)
                .clip(ShapeTokens.tile),
        )
        Column(Modifier.weight(1f)) {
            CatalogText(
                text = stringResource(R.string.mpris_catalog_next, next.number).uppercase(),
                style = typography.labelSmall,
                color = colors.primary,
                fontWeight = FontWeight.ExtraBold,
            )
            CatalogText(next.name, typography.bodyLarge, colors.onSurface, FontWeight.Bold)
            next.minutes?.let { CatalogText(formatMinutes(it), typography.bodySmall, colors.onSurfaceVariant) }
        }
        if (onAdvance != null) Icon(AppIcons.ChevronRight, null, tint = colors.onSurfaceVariant)
    }
}
