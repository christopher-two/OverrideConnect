/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.domain.usecase

import org.kde.kdeconnect.feature.findmyphone.domain.repository.PhoneRingerRepository

/** It has started when it returns, so that whoever stops it next is sure to do it after. */
class StartRingingUseCase(private val phoneRingerRepository: PhoneRingerRepository) {
    operator fun invoke(deviceId: String) = phoneRingerRepository.start(deviceId)
}
