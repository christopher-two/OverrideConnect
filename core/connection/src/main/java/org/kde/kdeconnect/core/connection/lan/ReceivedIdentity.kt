/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import org.kde.kdeconnect.core.protocol.NetworkPacket

/** What another device says about itself before the connection is encrypted, so it can't be trusted yet. */
internal class ReceivedIdentity(val packet: NetworkPacket, val isDeviceTrusted: Boolean) {
    val deviceId: String
        get() = packet.getString("deviceId")

    val deviceName: String
        get() = packet.getString("deviceName")

    val protocolVersion: Int
        get() = packet.getInt("protocolVersion")

    /** Whether it can tell which of two simultaneous connections to keep, see [ConnectionNumbers]. */
    val supportsTieBreak: Boolean
        get() = packet.getBoolean(SUPPORTS_TIE_BREAK)

    companion object {
        const val SUPPORTS_TIE_BREAK = "supportsTieBreak"
    }
}
