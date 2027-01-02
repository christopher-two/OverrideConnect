/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.ui.image.rememberImage
import org.kde.kdeconnect.feature.media.presentation.shapes.CoverLook
import org.kde.kdeconnect.feature.media.presentation.shapes.flowerOutline
import org.kde.kdeconnect.feature.media.presentation.shapes.rememberMorphingShape
import org.kde.kdeconnect.feature.media.presentation.shapes.squircleOutline

/** A flower while the music plays, and a rounded square when it stops. */
@Composable
internal fun MusicCover(
    cover: Picture?,
    look: CoverLook,
    isPlaying: Boolean,
    isFullSize: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = rememberMorphingShape(isPlaying to look) {
        if (isPlaying) flowerOutline(look.lobes, look.depth) else squircleOutline()
    }
    val scale by animateFloatAsState(
        if (isFullSize) 1f else 0.9f,
        spring(dampingRatio = 0.6f, stiffness = 200f),
        label = "coverScale",
    )
    Crossfade(
        targetState = cover,
        animationSpec = tween(500),
        label = "cover",
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                this.shape = shape()
                clip = true
                scaleX = scale
                scaleY = scale
            },
    ) { shown ->
        val image = rememberImage(shown)
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            NoCover()
        }
    }
}

@Composable
private fun NoCover() {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = AppIcons.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxSize(0.4f),
        )
    }
}
