/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.unit.offset
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsAction
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsState
import org.kde.kdeconnect.feature.media.presentation.player.layout.PEEK_TAB_HEIGHT

/**
 * The lyrics at the bottom of the player: a single verse while closed, and the whole song once open.
 *
 * @param openness from 0 to 1
 * @param isWide whether it has a column of its own, and then it can't be closed
 * @param onSeek null if the song can't be moved
 * @param onShare null if there are no words to share
 */
@Composable
internal fun LyricsCard(
    state: LyricsState,
    position: () -> Long,
    openness: () -> Float,
    isWide: Boolean,
    onAction: (LyricsAction) -> Unit,
    onOpenChange: (Boolean) -> Unit,
    onSeek: ((Long) -> Unit)?,
    onShare: (() -> Unit)?,
) {
    val currentOpenness by rememberUpdatedState(openness)
    val showsPanel by remember { derivedStateOf { currentOpenness() > 0.5f } }
    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                // While collapsed, the card leaves room above it for its tab
                .layout { measurable, constraints ->
                    val top = (PEEK_TAB_HEIGHT * (1 - openness())).dp.roundToPx()
                    val card = measurable.measure(constraints.offset(vertical = -top))
                    layout(constraints.maxWidth, constraints.maxHeight) { card.place(0, top) }
                }
                .graphicsLayer {
                    // Its radius moves, so it can't be one of the fixed ones
                    shape = RoundedCornerShape(lerp(28.dp, 36.dp, openness()))
                    clip = true
                }
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            if (showsPanel) {
                LyricsPanel(
                    lookup = state.lookup,
                    position = position,
                    isLarge = isWide,
                    onAction = onAction,
                    onSeek = onSeek,
                    onClose = { onOpenChange(false) }.takeIf { !isWide },
                    onShare = onShare,
                    modifier = Modifier.graphicsLayer { alpha = 2 * openness() - 1 },
                )
            } else {
                LyricsPeek(
                    lookup = state.lookup,
                    position = position,
                    onClick = { onOpenChange(true) },
                    modifier = Modifier.graphicsLayer { alpha = 1 - 2 * openness() },
                )
            }
        }
        if (!showsPanel) {
            LyricsTab(
                onClick = { onOpenChange(true) },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .graphicsLayer { alpha = 1 - 2 * openness() },
            )
        }
    }
}
