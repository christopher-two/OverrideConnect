/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device


internal data class PacketTypeCount(
    val packetType: String,
    var received: Int = 0,
    var sentSuccessful: Int = 0,
    var sentFailed: Int = 0,
    var total: Int = 0
)
