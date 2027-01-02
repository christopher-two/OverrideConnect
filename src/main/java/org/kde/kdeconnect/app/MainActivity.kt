/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.app.navigation.KdeConnectApp
import org.kde.kdeconnect.app.navigation.openTool
import org.kde.kdeconnect.app.presentation.MainViewModel
import org.kde.kdeconnect.core.ui.ComposeActivity
import org.kde.kdeconnect.core.device.PairingAnswer
import org.kde.kdeconnect.core.device.ToolScreen
import org.kde.kdeconnect.core.ui.input.LocalVolumeKeys
import org.kde.kdeconnect.core.ui.input.VolumeKeys
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.navigation.controller.NavigationController
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchRequest
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchTarget
import org.kde.kdeconnect.feature.navigation.navigator.MainNavigator
import org.kde.kdeconnect.feature.navigation.navigator.NavigationStateSaver
import org.kde.kdeconnect.feature.navigation.navigator.RootNavigator
import org.koin.android.ext.android.inject
import org.koin.android.scope.AndroidScopeComponent
import org.koin.androidx.scope.activityRetainedScope
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.scope.Scope

class MainActivity : ComposeActivity(), AndroidScopeComponent {

    override val scope: Scope by activityRetainedScope()

    private val viewModel: MainViewModel by viewModel()
    private val rootNavigator: RootNavigator by inject()
    private val mainNavigator: MainNavigator by inject()
    private val navigationController: NavigationController by inject()
    private val navigationStateSaver: NavigationStateSaver by inject()

    private val volumeKeys = VolumeKeys()

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean =
        volumeKeys.onKeyDown(event) || super.onKeyDown(keyCode, event)

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean =
        volumeKeys.onKeyUp(event) || super.onKeyUp(keyCode, event)

    private val upfrontPermissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onPermissionsGranted(AppPermission.entries.filter { results[it.androidName] == true }.toSet())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedNavigation = savedInstanceState?.getString(STATE_NAVIGATION)
        when {
            savedNavigation != null -> navigationStateSaver.restore(savedNavigation)
            savedInstanceState == null && !openRequestedScreen(intent) -> openLastDevice()
        }
        lifecycleScope.launch {
            mainNavigator.state
                .map { it.selectedDeviceId }
                .distinctUntilChanged()
                .collect(viewModel::onDeviceSelected)
        }

        setComposeContent {
            CompositionLocalProvider(LocalVolumeKeys provides volumeKeys) {
                KdeConnectApp(
                    rootNavigator = rootNavigator,
                    mainNavigator = mainNavigator,
                    navigationController = navigationController,
                )
            }
        }

        requestUpfrontPermissionsIfNeeded(savedInstanceState)
    }

    override fun onStart() {
        super.onStart()
        viewModel.onStart()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(STATE_NAVIGATION, navigationStateSaver.save())
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openRequestedScreen(intent)
    }

    private fun openLastDevice() {
        viewModel.lastDeviceId()?.let(navigationController::showDevice)
    }

    /**
     * Opens the screen that [intent] asks for, if any, after answering the pairing request that it
     * carries. Returns whether there was one.
     */
    private fun openRequestedScreen(intent: Intent): Boolean {
        val isAlreadyHandled = (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0
        if (isAlreadyHandled) return false

        val request = LaunchRequest(
            deviceId = intent.getStringExtra(EXTRA_DEVICE_ID),
            asksForDeviceList = intent.hasExtra(FLAG_FORCE_OVERVIEW),
            rejectsPairing = intent.getStringExtra(PAIR_REQUEST_STATUS) == PAIRING_REJECTED,
            tool = ToolScreen.entries.find { it.name == intent.getStringExtra(EXTRA_TOOL) },
            playerName = intent.getStringExtra(EXTRA_PLAYER),
            pluginKey = intent.getStringExtra(EXTRA_PLUGIN_KEY),
        )
        val deviceId = request.deviceId
        if (!request.asksForDeviceList && deviceId != null) {
            answerPairing(deviceId, intent.getStringExtra(PAIR_REQUEST_STATUS))
        }
        when (val target = viewModel.launchTargetOf(request)) {
            LaunchTarget.Devices -> navigationController.showDevices()
            is LaunchTarget.Device -> navigationController.showDevice(target.deviceId)
            is LaunchTarget.Tool -> {
                navigationController.showDevice(target.deviceId)
                navigationController.openTool(target.screen, target.deviceId, target.playerName)
            }
            is LaunchTarget.PluginSettings -> {
                navigationController.showDevice(target.deviceId)
                navigationController.showPluginSettings(target.deviceId, target.pluginKey)
            }
            null -> return false
        }
        return true
    }

    private fun answerPairing(deviceId: String, pairStatus: String?) {
        when (pairStatus) {
            PAIRING_ACCEPTED -> viewModel.onPairingAnswered(deviceId, PairingAnswer.Accept)
            PAIRING_REJECTED -> viewModel.onPairingAnswered(deviceId, PairingAnswer.Reject)
        }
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
        private const val STATE_NAVIGATION = "navigation"
        const val EXTRA_DEVICE_ID = "deviceId"
        const val PAIR_REQUEST_STATUS = "pair_req_status"
        const val PAIRING_ACCEPTED = "accepted"
        const val PAIRING_REJECTED = "rejected"
        const val PAIRING_PENDING = "pending"
        const val FLAG_FORCE_OVERVIEW = "forceOverview"
        const val EXTRA_TOOL = "tool"
        const val EXTRA_PLAYER = "player"
        const val EXTRA_PLUGIN_KEY = "pluginKey"
    }
}
