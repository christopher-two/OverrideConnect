/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.ui.image.rememberImage

/** The icon of an app, in a tile as big as the ones of the other rows. */
@Composable
internal fun NotificationAppIcon(icon: Picture?) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(ShapeTokens.tile)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        rememberImage(icon)?.let { image ->
            Image(bitmap = image, contentDescription = null, modifier = Modifier.size(32.dp))
        }
    }
}
