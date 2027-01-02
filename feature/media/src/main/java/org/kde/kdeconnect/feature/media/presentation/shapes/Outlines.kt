/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.shapes

import androidx.compose.ui.util.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

private const val OUTLINE_POINTS = 96

/**
 * A closed curve as x,y pairs in -1..1. Every outline has the same number of points, so any one can
 * be morphed into any other point by point.
 */
private fun outline(point: (angle: Double) -> Pair<Double, Double>): FloatArray {
    val points = FloatArray(OUTLINE_POINTS * 2)
    for (i in 0 until OUTLINE_POINTS) {
        val (x, y) = point(i * 2 * PI / OUTLINE_POINTS - PI / 2)
        points[2 * i] = x.toFloat()
        points[2 * i + 1] = y.toFloat()
    }
    return points
}

/** A scalloped circle with [lobes] bumps, each [depth] of the radius deep. */
internal fun flowerOutline(lobes: Int, depth: Float): FloatArray = outline { a ->
    val r = 1 - depth + depth * cos(lobes * a)
    r * cos(a) to r * sin(a)
}

/** A rounded square. */
internal fun squircleOutline(power: Double = 5.0): FloatArray = outline { a ->
    val c = cos(a)
    val s = sin(a)
    sign(c) * abs(c).pow(2 / power) to sign(s) * abs(s).pow(2 / power)
}

internal fun lerpOutline(from: FloatArray, to: FloatArray, t: Float): FloatArray =
    FloatArray(from.size) { lerp(from[it], to[it], t) }
