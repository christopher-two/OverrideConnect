/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.connection

import org.kde.kdeconnect.core.device.protocol.NetworkPacket

fun interface PacketReceiver {
    fun onPacketReceived(np: NetworkPacket)
}
