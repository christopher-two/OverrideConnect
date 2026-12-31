/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** How many letters behind the one being reached still glow strongly. */
private const val GLOW_TAIL = 5

/**
 * A verse in a window one line tall. Its letters light up as they are sung and, when the verse takes
 * more than a line, it rolls up like a prompter to keep the line being sung in the middle.
 *
 * @param sung how much of the verse has been sung, from 0 to 1
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PrompterVerse(text: String, sung: () -> Float, modifier: Modifier = Modifier) {
    // The position arrives a few times a second; gliding between readings keeps the light moving
    val lit by animateFloatAsState(sung() * text.length, tween(260, easing = LinearEasing), label = "lit")
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    var window by remember { mutableIntStateOf(0) }

    val target = layout?.let { result ->
        val line = result.getLineForOffset(lit.toInt().coerceIn(0, (text.length - 1).coerceAtLeast(0)))
        window / 2f - (result.getLineTop(line) + result.getLineBottom(line)) / 2f
    } ?: 0f
    val roll = remember(text) { Animatable(0f) }
    var placed by remember(text) { mutableStateOf(false) }
    val motion = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(target, layout != null) {
        if (layout == null || window == 0) return@LaunchedEffect
        if (placed) {
            roll.animateTo(target, motion)
        } else {
            roll.snapTo(target)
            placed = true
        }
    }

    val colors = MaterialTheme.colorScheme
    val glow = with(LocalDensity.current) { 10.dp.toPx() }
    val rolls = (layout?.lineCount ?: 1) > 1
    val mask = colors.scrim
    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { window = it.height }
            // Only a verse that rolls needs its neighbouring lines faded away
            .graphicsLayer { if (rolls) compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                if (rolls) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.26f to mask,
                            0.74f to mask,
                            1f to Color.Transparent,
                        ),
                        blendMode = BlendMode.DstIn,
                    )
                }
            }
            .clipToBounds()
    ) {
        Text(
            text = illuminated(text, lit, colors.primary, colors.onSurface.copy(alpha = 0.32f), glow),
            fontSize = 21.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            onTextLayout = { layout = it },
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(Alignment.Top, unbounded = true)
                .graphicsLayer { translationY = if (placed) roll.value else target }
                .padding(horizontal = 8.dp),
        )
    }
}

/** [text] with its first [lit] letters switched on, the latest ones glowing the most. */
private fun illuminated(text: String, lit: Float, on: Color, off: Color, glow: Float): AnnotatedString {
    var reached = lit.toInt().coerceIn(0, text.length)
    // Never split a character made of two halves
    if (reached < text.length && text[reached].isLowSurrogate()) reached++
    var tail = (reached - GLOW_TAIL).coerceAtLeast(0)
    if (tail < text.length && text[tail].isLowSurrogate()) tail--
    return buildAnnotatedString {
        append(text)
        addStyle(SpanStyle(color = off), 0, text.length)
        addStyle(SpanStyle(color = on, shadow = Shadow(on.copy(alpha = 0.35f), blurRadius = glow)), 0, reached)
        addStyle(SpanStyle(shadow = Shadow(on.copy(alpha = 0.9f), blurRadius = glow * 1.6f)), tail, reached)
        if (reached < text.length) {
            // The letter on its way fades in
            val end = reached + Character.charCount(text.codePointAt(reached))
            val part = (lit - reached).coerceIn(0f, 1f)
            addStyle(SpanStyle(color = lerp(off, on, part)), reached, end)
        }
    }
}
