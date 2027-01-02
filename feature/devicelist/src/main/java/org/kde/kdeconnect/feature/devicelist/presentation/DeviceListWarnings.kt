/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList
import org.kde.kdeconnect.feature.devicelist.domain.model.NetworkStatus

/** The warnings to show, in order. Without the permissions nothing else can be relied on, so they go alone. */
internal fun deviceListWarnings(
    missingPermissions: Set<AppPermission>,
    network: NetworkStatus,
    devices: DeviceList,
): List<DeviceListWarning> {
    if (missingPermissions.isNotEmpty()) {
        return buildList {
            if (AppPermission.LocalNetwork in missingPermissions) add(DeviceListWarning.NoLocalNetworkPermission)
            if (AppPermission.Notifications in missingPermissions) add(DeviceListWarning.NoNotificationsPermission)
        }
    }
    // With a device within reach there is a connection, whatever Android says
    val isOnline = network.isAvailable || devices.connected.isNotEmpty() || devices.nearby.isNotEmpty()
    return buildList {
        if (devices.hasDuplicateNames) add(DeviceListWarning.DuplicateNames)
        if (!isOnline) {
            add(DeviceListWarning.NoNetwork)
        } else if (!network.isTrusted) {
            add(DeviceListWarning.UntrustedNetwork)
        }
    }
}
