/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

/** The ports of the protocol, which the other devices expect. */
internal object LanPorts {
    /** Where every device listens for announcements. */
    const val UDP = 1716

    const val MIN = 1716
    const val MAX = 1764

    /** The payloads leave the first ports free for the links. */
    const val PAYLOAD_MIN = 1739
}
