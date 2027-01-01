/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import androidx.core.content.getSystemService
import org.kde.kdeconnect.app.KdeConnect
import org.kde.kdeconnect.core.connection.DeviceConnections
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class KdeConnectBroadcastReceiver : BroadcastReceiver(), KoinComponent {
    private val deviceConnections: DeviceConnections by inject()

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                Log.i("KdeConnect", "MyUpdateReceiver")
                BackgroundService.start(context)
            }

            Intent.ACTION_BOOT_COMPLETED -> {
                Log.i("KdeConnect", "KdeConnectBroadcastReceiver")
                if (wasForceStopped(context)) {
                    Log.i("KdeConnect", "Not starting after a force stop")
                    return
                }
                BackgroundService.start(context)
            }

            WifiManager.SUPPLICANT_CONNECTION_CHANGE_ACTION, WifiManager.WIFI_STATE_CHANGED_ACTION, ConnectivityManager.CONNECTIVITY_ACTION -> {
                Log.i("KdeConnect", "Connection state changed, trying to connect")
                deviceConnections.refresh()
            }

            Intent.ACTION_SCREEN_ON -> {
                deviceConnections.refresh()
            }

            else -> Log.i("BroadcastReceiver", "Ignoring broadcast event: ${intent.action}")
        }
    }

    // Since Android 15, BOOT_COMPLETED is also sent when the app leaves the stopped state. After a force
    // stop that happens right away, because the system always rebinds our NotificationListenerService.
    private fun wasForceStopped(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) {
            return false
        }
        val activityManager = context.getSystemService<ActivityManager>() ?: return false
        return activityManager.getHistoricalProcessStartReasons(1).firstOrNull()?.wasForceStopped() == true
    }
}
