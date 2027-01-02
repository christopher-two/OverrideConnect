/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

/** Why the devices of the user may not be in the list, or may not be the ones they seem. */
enum class DeviceListWarning {
    NoLocalNetworkPermission,
    NoNotificationsPermission,
    DuplicateNames,
    UntrustedNetwork,
    NoNetwork,
}
