/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import android.util.Log
import androidx.core.content.edit
import java.security.cert.Certificate
import java.security.cert.CertificateException
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType

/** The devices that are paired, and what has to be known about them while they aren't connected. */
class TrustedDevices(private val context: Context) {

    private val trusted: SharedPreferences
        get() = context.getSharedPreferences("trusted_devices", Context.MODE_PRIVATE)

    fun isTrusted(deviceId: String): Boolean = trusted.getBoolean(deviceId, false)

    fun getAll(): List<String> = trusted.all.keys.filter(::isTrusted)

    fun add(deviceId: String) = trusted.edit { putBoolean(deviceId, true) }

    fun remove(deviceId: String) {
        trusted.edit { remove(deviceId) }
        getSettings(deviceId).edit { clear() }
    }

    fun removeAll() {
        trusted.all.keys.toList().forEach { deviceId ->
            Log.d(TAG, "Removing device: $deviceId")
            trusted.edit { remove(deviceId) }
        }
    }

    /** What the device is like, and which of its plugins the user turned on or off. */
    fun getSettings(deviceId: String): SharedPreferences = context.getSharedPreferences(deviceId, Context.MODE_PRIVATE)

    /** Without its capabilities, as the device tells them each time it connects. */
    fun saveInfo(info: DeviceInfo) = getSettings(info.id).edit {
        putString(KEY_CERTIFICATE, Base64.encodeToString(info.certificate.encoded, Base64.DEFAULT))
        putString(KEY_NAME, info.name)
        putString(KEY_TYPE, info.type.toString())
        putInt(KEY_PROTOCOL_VERSION, info.protocolVersion)
    }

    /** @throws CertificateException if there is no certificate stored (ie: the device isn't trusted) */
    @Throws(CertificateException::class)
    fun loadInfo(deviceId: String): DeviceInfo {
        val settings = getSettings(deviceId)
        return DeviceInfo(
            id = deviceId,
            certificate = getCertificate(deviceId),
            name = settings.getString(KEY_NAME, null) ?: "unknown",
            type = DeviceType.fromString(settings.getString(KEY_TYPE, null) ?: "desktop"),
            protocolVersion = getProtocolVersion(deviceId),
        )
    }

    /** The last one that the device had. */
    fun getProtocolVersion(deviceId: String): Int = getSettings(deviceId).getInt(KEY_PROTOCOL_VERSION, 0)

    fun hasCertificate(deviceId: String): Boolean =
        !getSettings(deviceId).getString(KEY_CERTIFICATE, null).isNullOrEmpty()

    /** @throws CertificateException if there is no certificate stored (ie: the device isn't trusted) */
    @Throws(CertificateException::class)
    fun getCertificate(deviceId: String): Certificate {
        val encoded = getSettings(deviceId).getString(KEY_CERTIFICATE, null).orEmpty()
        return CertificateReader.parse(Base64.decode(encoded, Base64.DEFAULT))
    }

    private companion object {
        const val TAG = "TrustedDevices"
        const val KEY_CERTIFICATE = "certificate"
        const val KEY_NAME = "deviceName"
        const val KEY_TYPE = "deviceType"
        const val KEY_PROTOCOL_VERSION = "protocolVersion"
    }
}
