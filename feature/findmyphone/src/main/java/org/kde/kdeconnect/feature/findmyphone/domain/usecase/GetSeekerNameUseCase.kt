/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.domain.usecase

import org.kde.kdeconnect.feature.findmyphone.domain.repository.PhoneRingerRepository

/** The name of the device that is looking for this phone. */
class GetSeekerNameUseCase(private val phoneRingerRepository: PhoneRingerRepository) {
    operator fun invoke(deviceId: String): String? = phoneRingerRepository.getDeviceName(deviceId)
}
