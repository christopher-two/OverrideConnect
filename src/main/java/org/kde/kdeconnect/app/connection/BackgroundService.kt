/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.MainThread
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.common.notifications.PersistentNotification
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.connection.DeviceLinks
import org.kde.kdeconnect.core.connection.NetworkAvailabilityImpl
import org.kde.kdeconnect.core.connection.NetworkWatcher
import org.kde.kdeconnect.core.device.DeviceNameFetcher
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.koin.android.ext.android.inject

/** Keeps the app running, and with it the links to the devices, while the user isn't in it. */
class BackgroundService : Service() {
    private val deviceLinks: DeviceLinks by inject()
    private val deviceRepository: DeviceRepository by inject()
    private val deviceNameFetcher: DeviceNameFetcher by inject()
    private val networkAvailability: NetworkAvailabilityImpl by inject()
    private val notificationFactory: ServiceNotificationFactory by inject()
    private val dispatchers: AppDispatchers by inject()

    private val scope by lazy { CoroutineScope(SupervisorJob() + dispatchers.io) }
    private val networkWatcher by lazy { NetworkWatcher(this, networkAvailability, ::onNetworkChange) }
    private val screenOnReceiver = KdeConnectBroadcastReceiver()

    /** This will called only once, even if we launch the service intent several times */
    @MainThread
    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate")
        keepNotificationUpdated()
        registerScreenOnReceiver()
        networkWatcher.start()
        deviceLinks.start()
    }

    private fun keepNotificationUpdated() {
        // Undispatched, so that no change is missed between this call and the first value, which is dropped
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            deviceRepository.observeConnectedDevices().drop(1).collect(::updateNotification)
        }
        val preferences: SharedPreferences = DefaultPreferences.get(this)
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            preferences.observeKeys(setOf(PersistentNotification.KEY_PERSISTENT_NOTIFICATION)).drop(1).collect {
                if (PersistentNotification.isPersistentNotificationEnabled(this@BackgroundService)) {
                    showInForeground()
                } else {
                    ServiceCompat.stopForeground(this@BackgroundService, ServiceCompat.STOP_FOREGROUND_REMOVE)
                }
            }
        }
    }

    private fun updateNotification(devices: List<ConnectedDevice>) {
        if (PersistentNotification.isPersistentNotificationEnabled(this)) {
            getSystemService<NotificationManager>()
                ?.notify(NOTIFICATION_ID, notificationFactory.create(devices))
        }
    }

    private fun onNetworkChange(network: Network?) {
        deviceNameFetcher.fetchIfNeeded() // There may have been no connection until now
        deviceLinks.refresh(network)
    }

    private fun registerScreenOnReceiver() {
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON)
        // See: https://developer.android.com/reference/android/net/ConnectivityManager.html#CONNECTIVITY_ACTION
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION)
        }
        registerReceiver(screenOnReceiver, filter)
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy")
        deviceLinks.stop()
        scope.cancel()
        unregisterReceiver(screenOnReceiver)
        networkWatcher.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand")
        if (PersistentNotification.isPersistentNotificationEnabled(this)) {
            showInForeground()
        }
        if (intent?.getBooleanExtra(EXTRA_REFRESH, false) == true) {
            deviceLinks.refresh()
        }
        return START_STICKY
    }

    private fun showInForeground() {
        val notification = notificationFactory.create(deviceRepository.getConnectedDevices())
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification)
            return
        }
        try {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE)
        } catch (e: IllegalStateException) { // To catch ForegroundServiceStartNotAllowedException
            Log.w(TAG, "Couldn't startForeground", e)
        }
    }

    companion object {
        private const val TAG = "KDE/BackgroundService"
        private const val NOTIFICATION_ID = 1
        private const val EXTRA_REFRESH = "refresh"

        fun start(context: Context) = start(context, Intent(context, BackgroundService::class.java))

        /** Starts it and looks for devices, even if it was already running. */
        fun startAndRefresh(context: Context) =
            start(context, Intent(context, BackgroundService::class.java).putExtra(EXTRA_REFRESH, true))

        private fun start(context: Context, intent: Intent) {
            try {
                ContextCompat.startForegroundService(context, intent)
            } catch (e: IllegalStateException) { // To catch ForegroundServiceStartNotAllowedException
                Log.w(TAG, "Couldn't start BackgroundService", e)
            }
        }
    }
}
