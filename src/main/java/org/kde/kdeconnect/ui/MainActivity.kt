/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.helpers.DeviceHelper
import org.kde.kdeconnect.ui.compose.KdeConnectApp

class MainActivity : ComposeActivity() {

    private val viewModel: MainViewModel by viewModels()
    private val permissionsVersion = MutableStateFlow(0)
    private var backStack: NavBackStack<NavKey>? = null
    private var pendingDestination: MainDestination? = null

    /** Set while a screen wants the volume keys for itself. */
    var volumeKeyHandler: ((up: Boolean) -> Unit)? = null

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val handler = volumeKeyHandler
        if (handler == null || !keyCode.isVolumeKey) return super.onKeyDown(keyCode, event)
        handler(keyCode == KeyEvent.KEYCODE_VOLUME_UP)
        return true
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        (volumeKeyHandler != null && keyCode.isVolumeKey) || super.onKeyUp(keyCode, event)

    private val Int.isVolumeKey: Boolean
        get() = this == KeyEvent.KEYCODE_VOLUME_UP || this == KeyEvent.KEYCODE_VOLUME_DOWN

    private val upfrontPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            results[Manifest.permission.ACCESS_LOCAL_NETWORK] == true
        ) {
            BackgroundService.ForceRefreshConnections(this)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            results[Manifest.permission.POST_NOTIFICATIONS] == true
        ) {
            KdeConnect.getInstance().reloadAllDevicePlugins()
        }
        permissionsVersion.value++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DeviceHelper.initializeDeviceId(this)

        val initialDestination = if (savedInstanceState == null) {
            resolveIntentDestination(intent, saveSelection = true) ?: savedSelectionDestination()
        } else {
            OverviewDestination
        }

        setComposeContent {
            val permissionsVersion by permissionsVersion.collectAsStateWithLifecycle()
            KdeConnectApp(
                viewModel = viewModel,
                initialDestination = initialDestination,
                permissionsVersion = permissionsVersion,
                onBackStackAvailable = { stack ->
                    backStack = stack
                    if (stack != null) {
                        pendingDestination?.let { destination ->
                            pendingDestination = null
                            stack.pushSingleTop(destination)
                        }
                    }
                },
            )
        }

        requestUpfrontPermissionsIfNeeded(savedInstanceState)
    }

    private fun savedSelectionDestination(): MainDestination {
        val savedDeviceId = viewModel.getSavedSelectedDevice()
        return if (savedDeviceId != null && KdeConnect.getInstance().getDevice(savedDeviceId) != null) {
            DeviceDestination(savedDeviceId)
        } else {
            viewModel.saveSelectedDevice(null)
            OverviewDestination
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val destination = resolveIntentDestination(intent, saveSelection = true) ?: return
        navigateSingleTop(destination)
    }

    private fun navigateSingleTop(destination: MainDestination) {
        val stack = backStack
        if (stack == null) {
            pendingDestination = destination
        } else {
            stack.pushSingleTop(destination)
        }
    }

    /**
     * Resolves the screen requested by an Intent, applying any pending pairing action.
     * Returns null if the Intent doesn't ask for a specific screen.
     */
    private fun resolveIntentDestination(intent: Intent, saveSelection: Boolean): MainDestination? {
        val intentAlreadyHandled = (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0
        if (intentAlreadyHandled) {
            return null
        }
        if (intent.hasExtra(FLAG_FORCE_OVERVIEW)) {
            Log.i(TAG, "Requested to start main overview")
            if (saveSelection) viewModel.saveSelectedDevice(null)
            return OverviewDestination
        }
        val deviceId = intent.getStringExtra(EXTRA_DEVICE_ID) ?: return null
        Log.i(TAG, "Loading selected device from parameter")
        val pairStatus = intent.getStringExtra(PAIR_REQUEST_STATUS)
        val targetDeviceId = if (pairStatus == null) {
            deviceId
        } else {
            Log.i(TAG, "Pair status is $pairStatus")
            onPairResultFromNotification(deviceId, pairStatus)
        }
        return if (targetDeviceId != null) {
            if (saveSelection) viewModel.saveSelectedDevice(targetDeviceId)
            DeviceDestination(targetDeviceId)
        } else {
            if (saveSelection) viewModel.saveSelectedDevice(null)
            OverviewDestination
        }
    }

    private fun onPairResultFromNotification(deviceId: String, pairStatus: String): String? {
        if (pairStatus != PAIRING_PENDING) {
            val device = KdeConnect.getInstance().getDevice(deviceId)
            if (device == null) {
                Log.w(TAG, "Reject pairing - device no longer exists: $deviceId")
                return null
            }
            when (pairStatus) {
                PAIRING_ACCEPTED -> device.acceptPairing()
                PAIRING_REJECTED -> device.cancelPairing()
            }
        }
        return if (pairStatus == PAIRING_ACCEPTED || pairStatus == PAIRING_PENDING) deviceId else null
    }

    private fun requestUpfrontPermissionsIfNeeded(savedInstanceState: Bundle?) {
        val missingPermissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_LOCAL_NETWORK) != PERMISSION_GRANTED &&
            !ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_LOCAL_NETWORK)
        ) {
            missingPermissions.add(Manifest.permission.ACCESS_LOCAL_NETWORK)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PERMISSION_GRANTED &&
            !ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.POST_NOTIFICATIONS)
        ) {
            missingPermissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (missingPermissions.isNotEmpty() && savedInstanceState == null) {
            upfrontPermissionsLauncher.launch(missingPermissions.toTypedArray())
        }
    }

    companion object {
        private const val TAG = "MainActivity"

        const val EXTRA_DEVICE_ID = "deviceId"
        const val PAIR_REQUEST_STATUS = "pair_req_status"
        const val PAIRING_ACCEPTED = "accepted"
        const val PAIRING_REJECTED = "rejected"
        const val PAIRING_PENDING = "pending"
        const val FLAG_FORCE_OVERVIEW = "forceOverview"
    }
}
