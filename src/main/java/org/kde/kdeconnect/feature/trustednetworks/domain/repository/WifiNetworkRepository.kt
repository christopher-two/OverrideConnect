/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.repository

/** The Wi-Fi network this device is connected to. */
interface WifiNetworkRepository {

    /** Whether the system lets the app know the name of the network. */
    fun canIdentifyNetwork(): Boolean

    /** The name of the network, or null if it's not available for any reason. */
    fun getCurrentNetwork(): String?
}
