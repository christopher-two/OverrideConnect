/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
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
fun flowerOutline(lobes: Int, depth: Float): FloatArray = outline { a ->
    val r = 1 - depth + depth * cos(lobes * a)
    r * cos(a) to r * sin(a)
}

/** A rounded square. */
fun squircleOutline(power: Double = 5.0): FloatArray = outline { a ->
    val c = cos(a)
    val s = sin(a)
    sign(c) * abs(c).pow(2 / power) to sign(s) * abs(s).pow(2 / power)
}

fun lerpOutline(from: FloatArray, to: FloatArray, t: Float): FloatArray =
    FloatArray(from.size) { lerp(from[it], to[it], t) }

/** The scallop a song's cover gets, so that songs look a little different from one another. */
data class CoverLook(val lobes: Int, val depth: Float)

private val coverLooks = listOf(CoverLook(9, 0.045f), CoverLook(4, 0.085f), CoverLook(12, 0.03f), CoverLook(7, 0.05f))

fun coverLookFor(title: String, artist: String): CoverLook =
    coverLooks[(31 * title.hashCode() + artist.hashCode()).mod(coverLooks.size)]

class OutlineShape(private val points: FloatArray) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path()
        for (i in 0 until points.size / 2) {
            val x = size.width / 2 * (1 + points[2 * i])
            val y = size.height / 2 * (1 + points[2 * i + 1])
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

private class Morphing(start: FloatArray) {
    var from = start
    var to = start
    val progress = Animatable(1f)

    fun current() = lerpOutline(from, to, progress.value)
}

/**
 * A shape that springs to [target] whenever [key] changes. Call the returned function while drawing
 * (inside a graphics layer) so that the animation doesn't recompose anything.
 */
@Composable
fun rememberMorphingShape(key: Any, target: () -> FloatArray): () -> Shape {
    val morph = remember { Morphing(target()) }
    LaunchedEffect(key) {
        val next = target()
        if (next.contentEquals(morph.to)) return@LaunchedEffect
        morph.from = morph.current()
        morph.to = next
        morph.progress.snapTo(0f)
        morph.progress.animateTo(1f, spring(dampingRatio = 0.6f, stiffness = 200f))
    }
    return { OutlineShape(morph.current()) }
}
