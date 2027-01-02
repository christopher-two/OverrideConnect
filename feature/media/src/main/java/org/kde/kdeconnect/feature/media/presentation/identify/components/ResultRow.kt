/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify.components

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogImage
import org.kde.kdeconnect.feature.media.presentation.catalog.components.CatalogText

/** @param seasonCount null while it isn't known, or for a film */
@Composable
internal fun ResultRow(
    result: CatalogResult,
    seasonCount: Int?,
    isChosen: Boolean,
    index: Int,
    count: Int,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val content = if (isChosen) colors.onPrimaryContainer else colors.onSurface
    val kind = if (result.isSeries) R.string.mpris_catalog_series else R.string.mpris_catalog_film
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(segmentShape(index, count))
            .background(if (isChosen) colors.primaryContainer else colors.surfaceContainer)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = SpacingTokens.sm),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CatalogImage(
            picture = result.image,
            width = 154,
            modifier = Modifier
                .size(width = 38.dp, height = 56.dp)
                .clip(ShapeTokens.compact),
        )
        Column(Modifier.weight(1f)) {
            CatalogText(result.name, MaterialTheme.typography.bodyLarge, content, FontWeight.ExtraBold)
            Text(
                text = listOfNotNull(
                    stringResource(kind),
                    result.year,
                    seasonCount?.let { stringResource(R.string.mpris_catalog_seasons, it) },
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = content,
            )
        }
        if (isChosen) Icon(AppIcons.Check, contentDescription = null, tint = content)
    }
}
