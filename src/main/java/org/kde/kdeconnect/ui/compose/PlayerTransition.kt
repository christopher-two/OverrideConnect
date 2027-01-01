/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose

import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.navigation3.ui.LocalNavAnimatedContentScope

/** Set around the navigation host. It is null elsewhere, such as in the player opened from a notification. */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** The now-playing card, which grows into the whole player. */
fun playerContainerKey(deviceId: String) = "player-container-$deviceId"

/** The cover of the song, which travels from the card to the player. */
fun playerCoverKey(deviceId: String) = "player-cover-$deviceId"

/**
 * Makes this element morph into the one with the same [key] on the screen being navigated to or from,
 * with the spring of the theme's motion scheme.
 *
 * @param shape what the element is clipped to while it travels
 */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.sharedPlayerBounds(key: String?, shape: Shape): Modifier {
    val scope = LocalSharedTransitionScope.current
    if (scope == null || key == null) return this
    val animatedScope = LocalNavAnimatedContentScope.current
    val motion = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
    return with(scope) {
        this@sharedPlayerBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = animatedScope,
            boundsTransform = BoundsTransform { _, _ -> motion },
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.FillWidth, Alignment.TopCenter),
            clipInOverlayDuringTransition = OverlayClip(shape),
        )
    }
}
