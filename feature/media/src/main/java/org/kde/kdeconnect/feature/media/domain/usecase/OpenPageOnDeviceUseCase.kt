/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository

class OpenPageOnDeviceUseCase(private val playerRepository: PlayerRepository) {
    operator fun invoke(deviceId: String, url: String) = playerRepository.openPage(deviceId, url)
}
