/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.data.repository

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.feature.findmyphone.domain.repository.PhoneRingerRepository
import org.kde.kdeconnect.plugins.findmyphone.FindMyPhonePlugin

class PhoneRingerRepositoryImpl(private val deviceRepository: DeviceRepository) : PhoneRingerRepository {

    override fun getDeviceName(deviceId: String): String? = deviceRepository.getDevice(deviceId)?.name

    override fun start(deviceId: String) {
        val plugin = pluginOf(deviceId) ?: return
        plugin.startPlaying()
        plugin.startFlashing()
        plugin.hideNotification()
    }

    override fun stop(deviceId: String) {
        val plugin = pluginOf(deviceId) ?: return
        plugin.stopPlaying()
        plugin.stopFlashing()
    }

    private fun pluginOf(deviceId: String): FindMyPhonePlugin? = deviceRepository.getPlugin(deviceId)
}
