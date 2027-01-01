/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.domain.usecase

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchRequest
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchTarget
import org.kde.kdeconnect.feature.navigation.deeplink.launchTargetFor

class GetLaunchTargetUseCase(private val deviceRepository: DeviceRepository) {
    operator fun invoke(request: LaunchRequest): LaunchTarget? =
        launchTargetFor(request) { deviceRepository.getDevice(it) != null }
}
