/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** A turning arrow with the seconds it jumps inside. */
@Composable
internal fun StepGlyph(seconds: Int, isForward: Boolean, color: Color = LocalContentColor.current) {
    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer { scaleX = if (isForward) -1f else 1f }
        ) {
            val stroke = 3.dp.toPx()
            val inset = stroke * 1.5f
            val radius = size.width / 2 - inset
            // Open at the top left, where the arrow head sits
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(radius * 2, radius * 2),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            val top = Offset(size.width / 2, inset)
            val head = Path().apply {
                moveTo(top.x + stroke, top.y - stroke * 1.6f)
                lineTo(top.x - stroke * 1.4f, top.y)
                lineTo(top.x + stroke, top.y + stroke * 1.6f)
                close()
            }
            drawPath(head, color)
        }
        Text(
            text = seconds.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Black,
            color = color,
        )
    }
}
