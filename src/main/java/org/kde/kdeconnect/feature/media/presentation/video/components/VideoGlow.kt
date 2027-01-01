/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.ui.image.rememberImage

/** The picture's colors spilling around it. Blurring needs Android 12, older ones go without. */
@Composable
internal fun VideoGlow(picture: Picture?, alpha: Float, modifier: Modifier = Modifier) {
    val image = rememberImage(picture)
    if (image == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    Image(
        bitmap = image,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        alpha = alpha,
        // Taller than the picture, so that the light reaches well above and below it
        modifier = modifier
            .graphicsLayer { scaleY = 1.2f }
            .blur(56.dp, BlurredEdgeTreatment.Unbounded),
    )
}
