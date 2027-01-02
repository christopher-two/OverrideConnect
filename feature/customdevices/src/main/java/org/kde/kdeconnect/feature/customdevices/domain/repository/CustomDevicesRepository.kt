/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.domain.repository

import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.core.connection.DeviceHost

interface CustomDevicesRepository : CustomDeviceHosts {

    fun setHosts(hosts: List<DeviceHost>)
}
