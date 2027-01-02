/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A button of a [TransportGroup]: it swells while pressed, squeezing its neighbours. */
@Composable
internal fun RowScope.TransportButton(
    label: String,
    onClick: () -> Unit,
    isEnabled: Boolean,
    restWeight: Float,
    corner: Dp,
    containerColor: Color,
    contentColor: Color,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val isPressed by source.collectIsPressedAsState()
    val weight by animateFloatAsState(if (isPressed) PRESSED_WEIGHT else restWeight, bouncySpring(), label = "weight")
    val radius by animateDpAsState(corner, bouncySpring(), label = "radius")
    val alpha = if (isEnabled) 1f else DISABLED_ALPHA
    Surface(
        onClick = onClick,
        enabled = isEnabled,
        // Its radius moves, so it can't be one of the fixed ones
        shape = RoundedCornerShape(radius.coerceAtLeast(0.dp)),
        color = containerColor.copy(alpha = alpha),
        contentColor = contentColor.copy(alpha = alpha),
        interactionSource = source,
        modifier = Modifier
            .weight(weight.coerceAtLeast(0.1f))
            .fillMaxHeight()
            .semantics { contentDescription = label },
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}

private const val PRESSED_WEIGHT = 2.6f
private const val DISABLED_ALPHA = 0.38f
