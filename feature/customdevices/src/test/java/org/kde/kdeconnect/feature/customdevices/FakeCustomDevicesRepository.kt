/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.repository.CustomDevicesRepository

class FakeCustomDevicesRepository(vararg initialHosts: String) : CustomDevicesRepository {

    private val hosts = MutableStateFlow(hosts(*initialHosts))

    override fun getHosts(): List<DeviceHost> = hosts.value

    override fun observeHosts(): Flow<List<DeviceHost>> = hosts

    override fun setHosts(hosts: List<DeviceHost>) {
        this.hosts.value = hosts.sortedBy { it.value }
    }
}
