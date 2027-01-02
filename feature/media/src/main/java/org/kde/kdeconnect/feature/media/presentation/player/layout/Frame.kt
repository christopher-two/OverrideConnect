/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.layout

import androidx.compose.ui.util.lerp

/** A rectangle in dp. */
data class Frame(val x: Float, val y: Float, val width: Float, val height: Float) {
    val right: Float get() = x + width
    val bottom: Float get() = y + height

    fun lerpTo(other: Frame, t: Float) = Frame(
        lerp(x, other.x, t),
        lerp(y, other.y, t),
        lerp(width, other.width, t).coerceAtLeast(0f),
        lerp(height, other.height, t).coerceAtLeast(0f),
    )
}
