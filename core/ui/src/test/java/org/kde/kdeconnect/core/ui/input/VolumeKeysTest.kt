/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.input

import android.view.KeyEvent
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VolumeKeysTest {

    private val volumeKeys = VolumeKeys()
    private val presses = mutableListOf<VolumeKeyPress>()
    private val handler: (VolumeKeyPress) -> Unit = { presses += it }

    private fun key(code: Int, repeats: Int = 0): KeyEvent = mockk {
        every { keyCode } returns code
        every { repeatCount } returns repeats
    }

    @Test
    fun leavesTheKeysAloneIfNobodyWantsThem() {
        assertFalse(volumeKeys.onKeyDown(key(KeyEvent.KEYCODE_VOLUME_UP)))
        assertFalse(volumeKeys.onKeyUp(key(KeyEvent.KEYCODE_VOLUME_UP)))
    }

    @Test
    fun handsOverTheVolumeKeysOnly() {
        volumeKeys.take(handler)
        assertTrue(volumeKeys.onKeyDown(key(KeyEvent.KEYCODE_VOLUME_UP)))
        assertTrue(volumeKeys.onKeyDown(key(KeyEvent.KEYCODE_VOLUME_DOWN, repeats = 2)))
        assertTrue(volumeKeys.onKeyUp(key(KeyEvent.KEYCODE_VOLUME_DOWN)))
        assertFalse(volumeKeys.onKeyDown(key(KeyEvent.KEYCODE_A)))
        assertEquals(
            listOf(VolumeKeyPress(isUp = true, isRepeat = false), VolumeKeyPress(isUp = false, isRepeat = true)),
            presses,
        )
    }

    @Test
    fun aScreenThatLeavesDoesNotTakeThemFromTheNextOne() {
        val next: (VolumeKeyPress) -> Unit = {}
        volumeKeys.take(next)
        volumeKeys.release(handler)
        assertTrue(volumeKeys.onKeyDown(key(KeyEvent.KEYCODE_VOLUME_UP)))
        volumeKeys.release(next)
        assertFalse(volumeKeys.onKeyDown(key(KeyEvent.KEYCODE_VOLUME_UP)))
    }
}
