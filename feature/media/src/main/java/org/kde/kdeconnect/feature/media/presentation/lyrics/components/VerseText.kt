/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens

@Composable
internal fun VerseText(
    text: AnnotatedString,
    distance: Int,
    isLarge: Boolean,
    isCompact: Boolean,
    onClick: (() -> Unit)?,
) {
    val focused = distance == 0
    val scale by animateFloatAsState(if (focused) 1f else 0.86f, spring(dampingRatio = 0.6f, stiffness = 300f), label = "scale")
    val blur by animateDpAsState(
        when (distance) {
            0 -> 0.dp
            1 -> 3.dp
            2 -> 4.5.dp
            else -> 6.dp
        },
        tween(350),
        label = "blur",
    )
    // Blurring needs Android 12; before that the other verses are dimmed instead
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurface,
        style = when {
            isCompact -> MaterialTheme.typography.titleLarge
            isLarge -> MaterialTheme.typography.displaySmall
            else -> MaterialTheme.typography.headlineSmall
        },
        fontWeight = if (focused) FontWeight.Black else FontWeight.Bold,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShapeTokens.tile)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(
                horizontal = 8.dp,
                vertical = when {
                    isCompact -> 6.dp
                    isLarge -> 16.dp
                    else -> 12.dp
                },
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0.5f)
                alpha = if (canBlur || focused) 1f else 0.5f
            }
            .then(if (blur > 0.dp) Modifier.blur(blur, BlurredEdgeTreatment.Unbounded) else Modifier),
    )
}
