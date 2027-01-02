/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.domain.model

data class TrustedNetworks(
    val isAnyNetworkTrusted: Boolean,
    val names: List<String>,
    /** The network this device is connected to, or null if it can't be known. */
    val currentNetwork: String?,
) {
    /** The current network, when adding it to the list would make a difference. */
    val addableNetwork: String?
        get() = currentNetwork?.takeIf { !isAnyNetworkTrusted && it !in names }
}
