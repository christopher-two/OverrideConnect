/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import org.kde.kdeconnect.app.domain.repository.LastDeviceRepository

class LastDeviceRepositoryImpl(private val context: Context) : LastDeviceRepository {

    private val preferences: SharedPreferences
        get() = context.getSharedPreferences("stored_menu_selection", Context.MODE_PRIVATE)

    override fun getLastDeviceId(): String? = preferences.getString(KEY_DEVICE_ID, null)

    override fun setLastDeviceId(deviceId: String?) = preferences.edit { putString(KEY_DEVICE_ID, deviceId) }

    private companion object {
        const val KEY_DEVICE_ID = "selected_device"
    }
}
