/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.domain.usecase

import org.kde.kdeconnect.app.domain.repository.LastDeviceRepository
import org.kde.kdeconnect.core.device.DeviceRepository

/** It doesn't suspend because the first screen depends on it, and another one would be seen before. */
class GetLastDeviceUseCase(
    private val lastDeviceRepository: LastDeviceRepository,
    private val deviceRepository: DeviceRepository,
) {
    /** Returns null if the device is no longer known. */
    operator fun invoke(): String? =
        lastDeviceRepository.getLastDeviceId()?.takeIf { deviceRepository.getDevice(it) != null }
}
