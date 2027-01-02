/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.data.repository

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.feature.device.domain.repository.DeviceControlRepository
import org.kde.kdeconnect.plugins.mpris.MprisPlugin

class DeviceControlRepositoryImpl(
    private val deviceRepository: DeviceRepository,
) : DeviceControlRepository {

    override fun requestPairing(deviceId: String) {
        deviceRepository.getDevice(deviceId)?.requestPairing()
    }

    override fun unpair(deviceId: String) {
        deviceRepository.getDevice(deviceId)?.unpair()
    }

    override fun hidePairingNotification(deviceId: String) {
        deviceRepository.getDevice(deviceId)?.hidePairingNotification()
    }

    override fun togglePlayback(deviceId: String, playerName: String) {
        deviceRepository.getPlugin<MprisPlugin>(deviceId)?.getPlayerStatus(playerName)?.sendPlayPause()
    }
}
