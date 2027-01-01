/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.data.repository

import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.repository.CustomDevicesRepository

class CustomDevicesRepositoryImpl(
    private val preferences: SharedPreferences,
) : CustomDevicesRepository {

    override fun getHosts(): List<DeviceHost> =
        preferences.getString(KEY_HOSTS, null).orEmpty()
            .split(HOST_DELIMITER)
            .mapNotNull(DeviceHost::parse)
            .distinct()
            .sortedBy { it.value }

    override fun observeHosts(): Flow<List<DeviceHost>> =
        preferences.observeKeys(setOf(KEY_HOSTS)).map { getHosts() }.distinctUntilChanged()

    override fun setHosts(hosts: List<DeviceHost>) = preferences.edit {
        putString(KEY_HOSTS, hosts.sortedBy { it.value }.joinToString(HOST_DELIMITER))
    }

    private companion object {
        const val KEY_HOSTS = "device_list_preference"
        const val HOST_DELIMITER = ","
    }
}
