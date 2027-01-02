/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device

import org.kde.kdeconnect.feature.device.domain.repository.DeviceControlRepository

class FakeDeviceControlRepository : DeviceControlRepository {

    val calls = mutableListOf<String>()

    override fun requestPairing(deviceId: String) {
        calls += "requestPairing"
    }

    override fun unpair(deviceId: String) {
        calls += "unpair"
    }

    override fun hidePairingNotification(deviceId: String) {
        calls += "hidePairingNotification"
    }

    override fun togglePlayback(deviceId: String, playerName: String) {
        calls += "togglePlayback $playerName"
    }
}
