/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.net.nsd.NsdServiceInfo
import android.os.Build
import java.net.Inet4Address
import java.net.InetAddress
import org.kde.kdeconnect.core.connection.isPrivateAddress
import org.kde.kdeconnect.core.connection.normalizedMappedIpv4Address

/**
 * Prefer a private address: if we reach the remote device through a public IPv6 it will
 * connect back from it too, and we discard connections from non-private addresses.
 */
internal fun NsdServiceInfo.preferredAddress(): InetAddress {
    val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        hostAddresses.map { it.normalizedMappedIpv4Address() }
    } else {
        emptyList()
    }
    return addresses.firstOrNull { it is Inet4Address && isPrivateAddress(it) }
        ?: addresses.firstOrNull { isPrivateAddress(it) }
        ?: host.normalizedMappedIpv4Address()
}
