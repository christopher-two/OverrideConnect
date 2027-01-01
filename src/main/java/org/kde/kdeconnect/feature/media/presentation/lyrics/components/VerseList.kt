/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.lyrics.components

import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

/**
 * A list with one verse in focus, in the middle, and the rest blurred.
 *
 * @param follow the verse to keep in the middle, or null to leave all the scrolling to the user. While
 * the user scrolls, the focus is on whatever passes through the middle.
 * @param verse draws one verse. Its last argument goes back to following.
 */
@Composable
internal fun VerseList(
    count: Int,
    follow: Int?,
    verse: @Composable (index: Int, distance: Int, follow: () -> Unit) -> Unit,
) {
    val listState = rememberLazyListState()
    var browsing by remember { mutableStateOf(false) }
    var placed by remember { mutableStateOf(false) }
    LaunchedEffect(listState) {
        listState.interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
                is DragInteraction.Start -> browsing = true
                is DragInteraction.Stop, is DragInteraction.Cancel -> {
                    delay(BROWSE_PAUSE_MS)
                    browsing = false
                }
            }
        }
    }
    val centered by remember { derivedStateOf { listState.centeredItem() } }
    val focus = if (follow == null || browsing) centered else follow

    LaunchedEffect(follow, browsing) {
        if (browsing) return@LaunchedEffect
        if (!placed) {
            val target = follow ?: 0
            // The first jump measures the verse, the second one centers it
            listState.scrollToItem(target)
            listState.scrollToItem(target, listState.halfOf(target))
            placed = true
        } else if (follow != null) {
            listState.animateScrollToItem(follow, listState.halfOf(follow))
            listState.animateScrollToItem(follow, listState.halfOf(follow))
        }
    }

    val mask = MaterialTheme.colorScheme.scrim
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            // Fade the verses out at the top and bottom edges
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.14f to mask,
                        0.86f to mask,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            // Half a screen at each end lets the first and last verse reach the middle
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = maxHeight * 0.5f,
                bottom = maxHeight * 0.5f,
            ),
        ) {
            items(count) { index ->
                verse(index, abs(index - focus)) { browsing = false }
            }
        }
    }
}

private fun LazyListState.centeredItem(): Int {
    val info = layoutInfo
    val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
    return info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - middle) }?.index ?: 0
}

/** Half the height of a verse, guessed from another one while it is still off screen. */
private fun LazyListState.halfOf(index: Int): Int {
    val items = layoutInfo.visibleItemsInfo
    return ((items.firstOrNull { it.index == index } ?: items.firstOrNull())?.size ?: 0) / 2
}

/** How long the list stays where the user left it before going back to the song. */
private const val BROWSE_PAUSE_MS = 4_000L
