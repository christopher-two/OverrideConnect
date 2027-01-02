/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp

/**
 * A 44dp tall slider. The track is a tonal bar with the active part in `primary` and an optional
 * [icon] at its start (rounded 16dp on the outer corners, 4dp on the inner ones, as in the mockup).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun KdeThickSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)?,
    valueRange: ClosedFloatingPointRange<Float>,
    icon: ImageVector?,
    modifier: Modifier = Modifier,
) {
    val state = remember(valueRange) { SliderState(value = value, trackRange = valueRange) }
    state.value = value
    val span = valueRange.endInclusive - valueRange.start
    Slider(
        state = state,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier = modifier.fillMaxWidth(),
        track = { sliderState ->
            val fraction = if (span > 0f) {
                ((sliderState.value - valueRange.start) / span).coerceIn(0f, 1f)
            } else {
                0f
            }
            Box(contentAlignment = Alignment.CenterStart) {
                SliderDefaults.Track(
                    sliderState = sliderState,
                    trackCornerSize = 16.dp,
                    modifier = Modifier.height(44.dp),
                    drawStopIndicator = null,
                )
                if (icon != null && fraction > 0.2f) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier
                            .padding(start = 14.dp)
                            .size(22.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        },
    )
}
