/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.mapper

import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeyStroke
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.plugins.mousepad.SpecialKeys

/** Null if there is nothing to send, as with a modifier on its own. */
internal fun KeyStroke.toNetworkPacket(): NetworkPacket? {
    // The keyboards of Android don't always tell the keys: what they write comes as text instead
    val packet = NetworkPacket(MousePadPlugin.PACKET_TYPE_MOUSEPAD_REQUEST)
    if (isAltPressed) packet["alt"] = true
    if (isCtrlPressed) packet["ctrl"] = true
    if (isMetaPressed) packet["super"] = true
    val hasModifier = isAltPressed || isCtrlPressed || isMetaPressed
    val specialKey = SpecialKeys.codeOf(keyCode)

    // A printable character already has the shift applied. Sending it too would make the other device hold Shift
    // while it types the shifted character, which is another symbol in some layouts ('&' -> '1' on AZERTY)
    if (isShiftPressed && (specialKey != null || hasModifier)) packet["shift"] = true

    when {
        specialKey != null -> packet["specialKey"] = specialKey
        // Alt changes the character, and it's the plain one that makes the shortcut
        hasModifier && displayLabel != 0 -> packet["key"] = displayLabel.toChar().toString().lowercase()
        unicodeChar != 0 -> packet["key"] = unicodeChar.toChar().toString()
        else -> return null
    }
    return packet
}
