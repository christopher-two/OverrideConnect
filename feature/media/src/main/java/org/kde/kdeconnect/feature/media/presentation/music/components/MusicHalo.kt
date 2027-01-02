/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import org.kde.kdeconnect.feature.media.presentation.shapes.CoverLook
import org.kde.kdeconnect.feature.media.presentation.shapes.flowerOutline
import org.kde.kdeconnect.feature.media.presentation.shapes.rememberMorphingShape
import org.kde.kdeconnect.feature.media.presentation.shapes.squircleOutline

/** A flower that turns behind the cover while the music plays. */
@Composable
internal fun MusicHalo(look: CoverLook, isPlaying: Boolean) {
    val shape = rememberMorphingShape(isPlaying to look) {
        if (isPlaying) flowerOutline(look.lobes, look.depth * 1.6f) else squircleOutline()
    }
    val alpha by animateFloatAsState(if (isPlaying) 0.75f else 0f, label = "halo")
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            rotation.animateTo(
                rotation.value + 360f,
                infiniteRepeatable(tween(TURN_MS, easing = LinearEasing)),
            )
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                this.shape = shape()
                clip = true
                rotationZ = rotation.value
                this.alpha = alpha
            }
            .background(MaterialTheme.colorScheme.primaryContainer)
    )
}

private const val TURN_MS = 28_000
