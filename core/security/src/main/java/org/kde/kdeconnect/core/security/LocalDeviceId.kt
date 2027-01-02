/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.UUID
import org.kde.kdeconnect.core.protocol.DeviceInfo

/** What tells this device from the others. It's created the first time and never changes. */
class LocalDeviceId(private val preferences: SharedPreferences) {

    val value: String by lazy {
        preferences.getString(KEY_DEVICE_ID, null)?.takeIf(DeviceInfo::isValidDeviceId) ?: create()
    }

    private fun create(): String {
        val id = UUID.randomUUID().toString().replace("-", "")
        preferences.edit { putString(KEY_DEVICE_ID, id) }
        return id
    }

    private companion object {
        const val KEY_DEVICE_ID = "device_id_preference"
    }
}
