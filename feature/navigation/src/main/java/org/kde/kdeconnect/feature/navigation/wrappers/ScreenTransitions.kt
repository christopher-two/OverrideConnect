/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.navigation3.ui.NavDisplay
import org.kde.kdeconnect.core.designsystem.theme.MotionTokens

// Fading to almost opaque keeps the other screen on show for as long as the change lasts
private const val BARELY_FADED = 0.99f

private fun stayBehind(duration: Int): ExitTransition =
    fadeOut(tween(duration), targetAlpha = BARELY_FADED)

/** The new screen comes up from the bottom, over the one that was there. */
fun pushTransition(): ContentTransform =
    slideInVertically(tween(MotionTokens.SCREEN)) { height -> height } togetherWith
        stayBehind(MotionTokens.SCREEN)

/** The opposite of [pushTransition]: the screen goes down and uncovers the previous one. */
fun popTransition(): ContentTransform =
    EnterTransition.None togetherWith
        slideOutVertically(tween(MotionTokens.SCREEN)) { height -> height }

/** Neither tab is on top of the other, so nothing moves. */
fun tabTransition(): ContentTransform =
    fadeIn(tween(MotionTokens.TAB)) togetherWith fadeOut(tween(MotionTokens.TAB))

/**
 * The player grows out of the card on the device screen and shrinks back into it. The shared elements
 * do the moving, so the screens themselves stay put until that has finished.
 */
private fun playerTransition(): ContentTransform =
    EnterTransition.None togetherWith stayBehind(MotionTokens.PLAYER)

/** For the entry of the player. */
val playerTransitions: Map<String, Any> =
    NavDisplay.transitionSpec { playerTransition() } +
        NavDisplay.popTransitionSpec { playerTransition() } +
        NavDisplay.predictivePopTransitionSpec { playerTransition() }
