/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.PairingAnswer

class AnswerPairingUseCase(
    private val deviceRepository: DeviceRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Returns false if the device is no longer known. */
    suspend operator fun invoke(deviceId: String, answer: PairingAnswer): Boolean = withContext(dispatchers.io) {
        val device = deviceRepository.getDevice(deviceId)
        when (answer) {
            PairingAnswer.Accept -> device?.acceptPairing()
            PairingAnswer.Reject -> device?.cancelPairing()
        }
        device != null
    }
}
