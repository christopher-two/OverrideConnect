/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.kde.kdeconnect.app.domain.usecase.GetLaunchTargetUseCase
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.PairingAnswer
import org.kde.kdeconnect.core.device.usecase.AnswerPairingUseCase
import org.kde.kdeconnect.core.device.usecase.GetLastDeviceUseCase
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.core.device.usecase.SetLastDeviceUseCase
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ApplyGrantedPermissionUseCase
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchRequest
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchTarget

class MainViewModel(
    observeLocalDeviceName: ObserveLocalDeviceNameUseCase,
    private val refreshConnections: RefreshConnectionsUseCase,
    private val applyGrantedPermission: ApplyGrantedPermissionUseCase,
    private val answerPairing: AnswerPairingUseCase,
    private val getLaunchTarget: GetLaunchTargetUseCase,
    private val getLastDevice: GetLastDeviceUseCase,
    private val setLastDevice: SetLastDeviceUseCase,
) : ViewModel() {

    init {
        // The other devices learn the new name when connecting
        observeLocalDeviceName().drop(1).onEach { refreshConnections() }.launchIn(viewModelScope)
    }

    fun onStart() {
        viewModelScope.launch { refreshConnections() }
    }

    fun onPermissionsGranted(permissions: Set<AppPermission>) {
        viewModelScope.launch { permissions.forEach { applyGrantedPermission(it) } }
    }

    fun onPairingAnswered(deviceId: String, answer: PairingAnswer) {
        viewModelScope.launch {
            if (!answerPairing(deviceId, answer)) {
                Log.w("MainViewModel", "Can't answer the pairing, the device no longer exists: $deviceId")
            }
        }
    }

    fun onDeviceSelected(deviceId: String?) {
        viewModelScope.launch { setLastDevice(deviceId) }
    }

    fun launchTargetOf(request: LaunchRequest): LaunchTarget? = getLaunchTarget(request)

    fun lastDeviceId(): String? = getLastDevice()
}
