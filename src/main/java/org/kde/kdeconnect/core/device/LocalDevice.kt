/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.SharedPreferences
import android.os.Build
import androidx.core.content.edit
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.core.security.DeviceCertificate

/** How this device presents itself to the others. */
class LocalDevice(
    private val preferences: SharedPreferences,
    private val deviceId: LocalDeviceId,
    private val deviceType: LocalDeviceType,
    private val deviceCertificate: DeviceCertificate,
    private val pluginFactory: PluginFactory,
) {
    val id: String
        get() = deviceId.value

    val type: DeviceType
        get() = deviceType.type

    /** The one that the user chose, or else the commercial one once it's known, or else the model. */
    val name: String
        get() = preferences.getString(KEY_DEVICE_NAME_PREFERENCE, null) ?: Build.MODEL

    val info: DeviceInfo
        get() = DeviceInfo(
            id = id,
            certificate = deviceCertificate.certificate,
            name = name,
            type = type,
            protocolVersion = PROTOCOL_VERSION,
            incomingCapabilities = pluginFactory.incomingCapabilities,
            outgoingCapabilities = pluginFactory.outgoingCapabilities,
        )

    fun rename(newName: String) {
        val cleanName = DeviceNameFilter.filterInvalidCharactersFromDeviceNameAndLimitLength(newName)
        preferences.edit { putString(KEY_DEVICE_NAME_PREFERENCE, cleanName) }
    }

    companion object {
        const val PROTOCOL_VERSION = 8
        const val KEY_DEVICE_NAME_PREFERENCE = "device_name_preference"
    }
}
