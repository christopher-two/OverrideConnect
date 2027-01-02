/*
 * SPDX-FileCopyrightText: 2024 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.content.SharedPreferences
import android.os.Build
import androidx.core.content.edit
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceNameFilter
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.security.DeviceCertificate
import org.kde.kdeconnect.core.security.LocalDeviceId

/** How this device presents itself to the others. */
class LocalDevice(
    private val preferences: SharedPreferences,
    private val deviceId: LocalDeviceId,
    private val deviceType: LocalDeviceType,
    private val deviceCertificate: DeviceCertificate,
    private val pluginFactory: PluginFactory,
) : LocalIdentity {
    override val id: String
        get() = deviceId.value

    override val type: DeviceType
        get() = deviceType.type

    /** The one that the user chose, or else the commercial one once it's known, or else the model. */
    override val name: String
        get() = preferences.getString(KEY_DEVICE_NAME_PREFERENCE, null) ?: Build.MODEL

    override val info: DeviceInfo
        get() = DeviceInfo(
            id = id,
            certificate = deviceCertificate.certificate,
            name = name,
            type = type,
            protocolVersion = DeviceInfo.PROTOCOL_VERSION,
            incomingCapabilities = pluginFactory.incomingCapabilities,
            outgoingCapabilities = pluginFactory.outgoingCapabilities,
        )

    fun rename(newName: String) {
        val cleanName = DeviceNameFilter.filterInvalidCharactersFromDeviceNameAndLimitLength(newName)
        preferences.edit { putString(KEY_DEVICE_NAME_PREFERENCE, cleanName) }
    }

    companion object {
        const val KEY_DEVICE_NAME_PREFERENCE = "device_name_preference"
    }
}
