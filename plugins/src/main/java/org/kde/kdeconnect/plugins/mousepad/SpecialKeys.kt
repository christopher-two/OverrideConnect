/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.view.KeyEvent

/** The numbers that the protocol gives to the keys that don't write anything. */
object SpecialKeys {

    private val codes: Map<Int, Int> = mapOf(
        KeyEvent.KEYCODE_DEL to 1,
        KeyEvent.KEYCODE_TAB to 2,
        KeyEvent.KEYCODE_ENTER to 12, // 3 is not used
        KeyEvent.KEYCODE_DPAD_LEFT to 4,
        KeyEvent.KEYCODE_DPAD_UP to 5,
        KeyEvent.KEYCODE_DPAD_RIGHT to 6,
        KeyEvent.KEYCODE_DPAD_DOWN to 7,
        KeyEvent.KEYCODE_PAGE_UP to 8,
        KeyEvent.KEYCODE_PAGE_DOWN to 9,
        KeyEvent.KEYCODE_MOVE_HOME to 10,
        KeyEvent.KEYCODE_MOVE_END to 11,
        KeyEvent.KEYCODE_NUMPAD_ENTER to 12,
        KeyEvent.KEYCODE_FORWARD_DEL to 13,
        KeyEvent.KEYCODE_ESCAPE to 14,
        KeyEvent.KEYCODE_SYSRQ to 15,
        KeyEvent.KEYCODE_SCROLL_LOCK to 16,
        KeyEvent.KEYCODE_CTRL_LEFT to 17,
        KeyEvent.KEYCODE_ALT_LEFT to 18,
        KeyEvent.KEYCODE_SHIFT_LEFT to 19,
        KeyEvent.KEYCODE_META_LEFT to 20,
        KeyEvent.KEYCODE_F1 to 21,
        KeyEvent.KEYCODE_F2 to 22,
        KeyEvent.KEYCODE_F3 to 23,
        KeyEvent.KEYCODE_F4 to 24,
        KeyEvent.KEYCODE_F5 to 25,
        KeyEvent.KEYCODE_F6 to 26,
        KeyEvent.KEYCODE_F7 to 27,
        KeyEvent.KEYCODE_F8 to 28,
        KeyEvent.KEYCODE_F9 to 29,
        KeyEvent.KEYCODE_F10 to 30,
        KeyEvent.KEYCODE_F11 to 31,
        KeyEvent.KEYCODE_F12 to 32,
    )

    /** Null if [keyCode] isn't one of them. */
    fun codeOf(keyCode: Int): Int? = codes[keyCode]

    fun requireCodeOf(keyCode: Int): Int = codes.getValue(keyCode)
}
