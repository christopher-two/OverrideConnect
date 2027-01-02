/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation

import android.os.Build
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.media.VolumeProviderCompat
import org.kde.kdeconnect.core.ui.input.VolumeKeyEffect

private const val VOLUME_UP = 1
private const val VOLUME_DOWN = -1

// Android 13 to 15 ignore the volume of a session that plays nothing
private val areKeysHeardWithTheScreenOff =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA

/** Changes the slides with the volume keys, with the screen off too where Android allows it. */
@Composable
internal fun SlideVolumeKeysEffect(onNext: () -> Unit, onPrevious: () -> Unit) {
    if (areKeysHeardWithTheScreenOff) {
        MediaSessionVolumeEffect(onNext = onNext, onPrevious = onPrevious)
    } else {
        VolumeKeyEffect { press ->
            if (!press.isRepeat) {
                if (press.isUp) onNext() else onPrevious()
            }
        }
    }
}

@Composable
private fun MediaSessionVolumeEffect(onNext: () -> Unit, onPrevious: () -> Unit) {
    val context = LocalContext.current
    val currentOnNext by rememberUpdatedState(onNext)
    val currentOnPrevious by rememberUpdatedState(onPrevious)
    DisposableEffect(context) {
        val volumeProvider = object : VolumeProviderCompat(VOLUME_CONTROL_RELATIVE, 0, 0) {
            override fun onAdjustVolume(direction: Int) {
                when (direction) {
                    VOLUME_UP -> currentOnNext()
                    VOLUME_DOWN -> currentOnPrevious()
                }
            }
        }
        val session = MediaSessionCompat(context, "kdeconnect").apply {
            setPlaybackState(
                PlaybackStateCompat.Builder().setState(PlaybackStateCompat.STATE_PLAYING, 0, 0f).build()
            )
            setPlaybackToRemote(volumeProvider)
            isActive = true
        }
        onDispose { session.release() }
    }
}
