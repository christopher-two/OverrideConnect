/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.showcase

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.components.KdeShapeBadge
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.shapes.segmentShape
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens

private const val SEGMENT_COUNT = 3
private val SampleSize = 88.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShapeShowcase() {
    val shapes = listOf(
        "compact" to ShapeTokens.compact,
        "tile" to ShapeTokens.tile,
        "standard" to ShapeTokens.standard,
        "prominent" to ShapeTokens.prominent,
        "expressive" to ShapeTokens.expressive,
        "hero" to ShapeTokens.hero,
        "sheet" to ShapeTokens.sheet,
        "pill" to ShapeTokens.pill,
    )
    ShowcaseSection("Shapes") {
        FlowRow(
            modifier = Modifier.padding(horizontal = SpacingTokens.md),
            horizontalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.sm),
        ) {
            shapes.forEach { (name, shape) ->
                Surface(
                    modifier = Modifier.size(SampleSize),
                    shape = shape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = name, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Cookie12Sided).forEach { shape ->
                KdeShapeBadge(
                    size = SampleSize,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    shape = shape,
                ) {
                    Icon(
                        imageVector = AppIcons.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
        Column(
            modifier = Modifier.padding(SpacingTokens.md),
            verticalArrangement = Arrangement.spacedBy(SpacingTokens.segment),
        ) {
            repeat(SEGMENT_COUNT) { index ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = segmentShape(index, SEGMENT_COUNT),
                    color = MaterialTheme.colorScheme.surfaceBright,
                ) {
                    Text(
                        text = "segmentShape($index, $SEGMENT_COUNT)",
                        modifier = Modifier.padding(SpacingTokens.md),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun ShapeShowcasePreview() {
    KdeTheme { ShapeShowcase() }
}
