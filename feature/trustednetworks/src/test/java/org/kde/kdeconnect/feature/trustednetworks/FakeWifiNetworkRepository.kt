/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks

import org.kde.kdeconnect.feature.trustednetworks.domain.repository.WifiNetworkRepository

class FakeWifiNetworkRepository(
    var canIdentify: Boolean = true,
    var current: String? = null,
) : WifiNetworkRepository {

    override fun canIdentifyNetwork(): Boolean = canIdentify

    override fun getCurrentNetwork(): String? = current
}
