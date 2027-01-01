/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.EncryptionInfo

interface DeviceDetailsRepository {

    /** Emits null, and ends, if the device isn't known. */
    fun observeDevice(deviceId: String): Flow<DeviceDetails?>

    fun observePairingEvents(deviceId: String): Flow<PairingEvent>

    fun getEncryptionInfo(deviceId: String): EncryptionInfo?
}
