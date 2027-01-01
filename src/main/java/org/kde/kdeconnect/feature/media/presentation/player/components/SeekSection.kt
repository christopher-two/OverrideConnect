/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.feature.media.presentation.format.formatTime

/**
 * The position bar with the elapsed and total time under it.
 *
 * @param dragged where the finger would leave it, while it's being moved
 * @param total what it says at the end
 */
@Composable
internal fun SeekSection(
    position: () -> Long,
    lengthMs: Long,
    isPlaying: Boolean,
    onDrag: (Long?) -> Unit,
    dragged: Long?,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    total: @Composable (elapsed: Long) -> Unit = { TimeLabel(formatTime(lengthMs)) },
) {
    val currentDragged by rememberUpdatedState(dragged)
    val shown = { currentDragged ?: position() }
    Column(modifier.fillMaxWidth()) {
        WavySeekBar(
            position = shown,
            length = lengthMs,
            isPlaying = isPlaying,
            onSeeking = { onDrag(it.toLong()) },
            onSeekFinished = {
                currentDragged?.let(onSeek)
                onDrag(null)
            },
            modifier = Modifier.height(32.dp),
        )
        val elapsed = shown().coerceIn(0, lengthMs.coerceAtLeast(0))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TimeLabel(formatTime(elapsed))
            total(elapsed)
        }
    }
}
