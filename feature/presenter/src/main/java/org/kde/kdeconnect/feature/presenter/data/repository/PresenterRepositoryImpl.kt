/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeStatus
import org.kde.kdeconnect.feature.presenter.domain.model.Presentation
import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey
import org.kde.kdeconnect.feature.presenter.domain.repository.PresenterRepository
import org.kde.kdeconnect.plugins.R
import org.kde.kdeconnect.plugins.presenter.PresenterPlugin

class PresenterRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
) : PresenterRepository {

    override fun observePresentation(deviceId: String): Flow<Presentation?> {
        val plugin = pluginOf(deviceId) ?: return flowOf(null)
        val sensitivityKey = context.getString(R.string.pref_presenter_sensitivity)
        val volumeKeysKey = context.getString(R.string.pref_presenter_enable_volume_keys)
        return combine(
            plugin.device.observeStatus(),
            plugin.preferences.observeKeys(setOf(sensitivityKey, volumeKeysKey)),
        ) { device, _ ->
            Presentation(
                device = device,
                usesVolumeKeys = plugin.preferences.getBoolean(volumeKeysKey, true),
                pointerSensitivity = plugin.preferences.getInt(sensitivityKey, 50),
            )
        }
    }

    override fun press(deviceId: String, key: PresenterKey) {
        val plugin = pluginOf(deviceId) ?: return
        when (key) {
            PresenterKey.NextSlide -> plugin.sendNext()
            PresenterKey.PreviousSlide -> plugin.sendPrevious()
            PresenterKey.Fullscreen -> plugin.sendFullscreen()
            PresenterKey.Exit -> plugin.sendEsc()
            PresenterKey.ZoomIn -> plugin.sendZoomIn()
            PresenterKey.ZoomOut -> plugin.sendZoomOut()
        }
    }

    override fun movePointer(deviceId: String, dx: Float, dy: Float) {
        pluginOf(deviceId)?.sendPointer(dx, dy)
    }

    override fun hidePointer(deviceId: String) {
        pluginOf(deviceId)?.stopPointer()
    }

    private fun pluginOf(deviceId: String): PresenterPlugin? = deviceRepository.getPlugin(deviceId)
}
