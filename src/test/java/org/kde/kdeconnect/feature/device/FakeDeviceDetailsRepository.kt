/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.EncryptionInfo
import org.kde.kdeconnect.feature.device.domain.repository.DeviceDetailsRepository

class FakeDeviceDetailsRepository(device: DeviceDetails?) : DeviceDetailsRepository {

    val device = MutableStateFlow(device)
    val pairingEvents = MutableSharedFlow<PairingEvent>()

    override fun observeDevice(deviceId: String): Flow<DeviceDetails?> = device

    override fun observePairingEvents(deviceId: String): Flow<PairingEvent> = pairingEvents

    override fun getEncryptionInfo(deviceId: String) = EncryptionInfo("local", "remote", protocolVersion = 8)
}
