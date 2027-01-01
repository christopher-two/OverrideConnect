/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.ui.image.rememberImage

@Composable
internal fun VideoPicture(picture: Picture?, quality: String?) {
    Crossfade(picture, animationSpec = tween(400), label = "picture") { shown ->
        val image = rememberImage(shown)
        if (image != null) {
            // Only pictures shaped like a screen are cropped to it, others are shown whole
            val aspect = image.width.toFloat() / image.height
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = if (aspect in 1.6f..1.95f) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainer),
            )
        } else {
            NoPicture(quality)
        }
    }
}

@Composable
private fun NoPicture(quality: String?) {
    val colors = MaterialTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .background(colors.primaryContainer),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(AppIcons.Movie, null, Modifier.size(56.dp), tint = colors.onPrimaryContainer)
        if (quality != null) {
            Text(
                text = quality,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onPrimaryContainer,
            )
        }
    }
}
