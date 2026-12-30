/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import androidx.annotation.DrawableRes
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.BackgroundService
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.helpers.DeviceHelper
import org.kde.kdeconnect.helpers.DefaultPreferences

data class MainDeviceItem(
    val id: String,
    val name: String,
    @DrawableRes val iconRes: Int,
)

data class MainUiState(
    val localDeviceName: String = "",
    @DrawableRes val localDeviceIconRes: Int = 0,
    val devices: List<MainDeviceItem> = emptyList(),
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val mainHandler = Handler(Looper.getMainLooper())
    private val defaultPreferences = DefaultPreferences.get(application)
    private val selectionPreferences: SharedPreferences =
        application.getSharedPreferences("stored_menu_selection", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        MainUiState(
            localDeviceName = DeviceHelper.getDeviceName(application),
            localDeviceIconRes = DeviceHelper.deviceType.toDrawableId(),
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val preferenceListener =
        SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
            if (key == null || key == DeviceHelper.KEY_DEVICE_NAME_PREFERENCE) {
                val name = DeviceHelper.getDeviceName(app)
                _uiState.update { it.copy(localDeviceName = name) }
                BackgroundService.ForceRefreshConnections(app)
            }
        }

    private val deviceListCallback = KdeConnect.DeviceListChangedCallback {
        mainHandler.post { refreshDevices() }
    }

    init {
        defaultPreferences.registerOnSharedPreferenceChangeListener(preferenceListener)
        KdeConnect.getInstance().addDeviceListChangedCallback("MainViewModel", deviceListCallback)
        refreshDevices()
    }

    fun refreshDevices() {
        val devices = KdeConnect.getInstance().devices.values
            .filter { it.isReachable && it.isPaired }
            .sortedBy { it.name.lowercase() }
            .map { device ->
                MainDeviceItem(
                    id = device.deviceId,
                    name = device.name,
                    iconRes = device.iconDrawable,
                )
            }
        _uiState.update { it.copy(devices = devices) }
    }

    fun refreshLocalDeviceName() {
        _uiState.update { it.copy(localDeviceName = DeviceHelper.getDeviceName(app)) }
    }

    fun onStart() {
        BackgroundService.ForceRefreshConnections(app)
        refreshLocalDeviceName()
        refreshDevices()
    }

    fun saveSelectedDevice(deviceId: String?) {
        selectionPreferences.edit { putString(STATE_SELECTED_DEVICE, deviceId) }
    }

    fun getSavedSelectedDevice(): String? =
        selectionPreferences.getString(STATE_SELECTED_DEVICE, null)

    override fun onCleared() {
        defaultPreferences.unregisterOnSharedPreferenceChangeListener(preferenceListener)
        KdeConnect.getInstance().removeDeviceListChangedCallback("MainViewModel")
        mainHandler.removeCallbacksAndMessages(null)
        super.onCleared()
    }

    companion object {
        const val STATE_SELECTED_DEVICE = "selected_device"
    }
}
