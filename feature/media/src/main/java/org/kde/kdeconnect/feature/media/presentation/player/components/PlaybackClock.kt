/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.components

import android.os.SystemClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.kde.kdeconnect.feature.media.domain.model.PlaybackPosition

/** Where the song or video is now. Reading it is what keeps the reader up to date while it plays. */
@Composable
internal fun rememberPlaybackClock(position: PlaybackPosition): () -> Long {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentPosition by rememberUpdatedState(position)
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(lifecycle, position.isPlaying) {
        if (!position.isPlaying) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                now = SystemClock.elapsedRealtime()
                delay(TICK_MS)
            }
        }
    }
    return remember { { currentPosition.at(now) } }
}

private const val TICK_MS = 200L
