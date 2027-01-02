/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository

class GetMediaRemoteUseCase(private val playerRepository: PlayerRepository) {
    /** It doesn't wait, so that the player has something to show from its first frame. */
    operator fun invoke(deviceId: String): MediaRemote? = playerRepository.getRemote(deviceId)
}
