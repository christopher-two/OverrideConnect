/*
 * SPDX-FileCopyrightText: 2024 TPJ Schikhof <kde@schikhof.eu>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.wifi.SupplicantState
import android.net.wifi.WifiManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.WifiNetworkRepository

class WifiNetworkRepositoryImpl(
    private val context: Context,
) : WifiNetworkRepository {

    override fun canIdentifyNetwork(): Boolean = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    override fun getCurrentNetwork(): String? {
        val wifiManager = context.getSystemService<WifiManager>() ?: return null
        val wifiInfo = try {
            wifiManager.connectionInfo
        } catch (e: SecurityException) {
            Log.w(TAG, "Not allowed to read the current network", e)
            return null
        }
        if (wifiInfo.supplicantState != SupplicantState.COMPLETED) return null
        return wifiInfo.ssid?.takeUnless { it.isBlank() || it.equals(UNKNOWN_SSID, ignoreCase = true) }
    }

    private companion object {
        const val TAG = "WifiNetworkRepository"
        const val UNKNOWN_SSID = "<unknown ssid>"
    }
}
