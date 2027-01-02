/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.data.repository

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeDevicesAndPlugins
import org.kde.kdeconnect.core.ui.R
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeSettings
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget
import org.kde.kdeconnect.feature.remoteinput.domain.repository.KeystrokeRepository
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin

class KeystrokeRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
) : KeystrokeRepository {

    override fun getSettings(): KeystrokeSettings {
        val preferences = DefaultPreferences.get(context)
        return KeystrokeSettings(
            isEnabled = preferences.getBoolean(context.getString(R.string.pref_sendkeystrokes_enabled), true),
            sendsSafeTextAtOnce =
                preferences.getBoolean(context.getString(R.string.pref_send_safe_text_immediately), true),
        )
    }

    override fun observeTargets(): Flow<List<KeystrokeTarget>> = deviceRepository.observeDevicesAndPlugins()
        .map { devices ->
            devices.filter { it.isReachable && it.isPaired && it.getPlugin<MousePadPlugin>() != null }
                .map { KeystrokeTarget(id = it.deviceId, name = it.name, type = it.deviceType) }
        }
}
