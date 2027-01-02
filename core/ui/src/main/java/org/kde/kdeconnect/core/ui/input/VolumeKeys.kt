/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.input

import android.view.KeyEvent

/** Hands the volume keys of the window over to the screen that wants them, if any. */
class VolumeKeys {

    private var handler: ((VolumeKeyPress) -> Unit)? = null

    fun take(newHandler: (VolumeKeyPress) -> Unit) {
        handler = newHandler
    }

    /** Does nothing if another screen has taken the keys since. */
    fun release(oldHandler: (VolumeKeyPress) -> Unit) {
        if (handler === oldHandler) handler = null
    }

    /** Returns whether a screen has taken [event]. */
    fun onKeyDown(event: KeyEvent): Boolean {
        val currentHandler = handler?.takeIf { isVolumeKey(event) } ?: return false
        currentHandler(
            VolumeKeyPress(
                isUp = event.keyCode == KeyEvent.KEYCODE_VOLUME_UP,
                isRepeat = event.repeatCount > 0,
            )
        )
        return true
    }

    fun onKeyUp(event: KeyEvent): Boolean = handler != null && isVolumeKey(event)

    private fun isVolumeKey(event: KeyEvent): Boolean =
        event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
}
