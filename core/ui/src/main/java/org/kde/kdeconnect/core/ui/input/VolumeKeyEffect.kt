/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState

/** While it's on screen, the volume keys do [onPress] and leave the volume of the phone alone. */
@Composable
fun VolumeKeyEffect(onPress: (VolumeKeyPress) -> Unit) {
    val volumeKeys = LocalVolumeKeys.current ?: return
    val currentOnPress by rememberUpdatedState(onPress)
    DisposableEffect(volumeKeys) {
        val handler: (VolumeKeyPress) -> Unit = { currentOnPress(it) }
        volumeKeys.take(handler)
        onDispose { volumeKeys.release(handler) }
    }
}
