/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.core.connection.DeviceHost

class FakeCustomDeviceHosts(vararg hosts: String) : CustomDeviceHosts {

    private val hosts = hosts.mapNotNull(DeviceHost::parse)

    override fun getHosts(): List<DeviceHost> = hosts

    override fun observeHosts(): Flow<List<DeviceHost>> = flowOf(hosts)
}
