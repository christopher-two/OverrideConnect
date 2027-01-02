/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.protocol.DeviceNameFilter

class LocalDeviceRepositoryImpl(
    private val localDevice: LocalDevice,
    private val preferences: SharedPreferences,
) : LocalDeviceRepository {

    override fun observeName(): Flow<String> =
        preferences.observeKeys(setOf(LocalDevice.KEY_DEVICE_NAME_PREFERENCE))
            .map { localDevice.name }
            .distinctUntilChanged()

    override fun setName(name: String) = localDevice.rename(name)

    override fun cleanName(name: String): String =
        DeviceNameFilter.filterInvalidCharactersFromDeviceName(name).take(DeviceNameFilter.MAX_DEVICE_NAME_LENGTH)
}
