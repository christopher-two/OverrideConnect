/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.mapper

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeyStroke

class KeyStrokeMapperTest {

    private fun packetOf(stroke: KeyStroke): Map<String, Any?> {
        val packet = stroke.toNetworkPacket() ?: return emptyMap()
        return listOf("key", "specialKey", "shift", "ctrl", "alt", "super").filter(packet::has).associateWith {
            when (it) {
                "key" -> packet.getString(it)
                "specialKey" -> packet.getInt(it)
                else -> packet.getBoolean(it)
            }
        }
    }

    @Test
    fun aCharacterAlreadyHasTheShift() = assertEquals(
        mapOf("key" to "&"),
        packetOf(KeyStroke(KeyEvent.KEYCODE_1, '&'.code, '1'.code, isShiftPressed = true)),
    )

    @Test
    fun aShortcutUsesThePlainLetter() = assertEquals(
        mapOf("key" to "c", "shift" to true, "ctrl" to true),
        packetOf(KeyStroke(KeyEvent.KEYCODE_C, 0, 'C'.code, isShiftPressed = true, isCtrlPressed = true)),
    )

    @Test
    fun aSpecialKeyKeepsTheShift() = assertEquals(
        mapOf("specialKey" to 4, "shift" to true),
        packetOf(KeyStroke(KeyEvent.KEYCODE_DPAD_LEFT, isShiftPressed = true)),
    )

    @Test
    fun aModifierAloneSendsNothing() =
        assertNull(KeyStroke(KeyEvent.KEYCODE_ALT_RIGHT, isAltPressed = true).toNetworkPacket())
}
