/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.ui.image.rememberImage
import org.kde.kdeconnect.feature.media.domain.model.CatalogPicture

/** A picture from the service, or the icon of a film until there is one. */
@Composable
internal fun CatalogImage(picture: CatalogPicture?, width: Int, modifier: Modifier = Modifier) {
    val image = rememberImage(rememberCatalogPicture(picture, width))
    val colors = MaterialTheme.colorScheme
    Box(modifier.background(colors.surfaceContainerHigh), contentAlignment = Alignment.Center) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(AppIcons.Movie, contentDescription = null, tint = colors.onSurfaceVariant)
        }
    }
}
