/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.guess.subtitlesKeyOf
import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository
import org.kde.kdeconnect.feature.media.domain.repository.VideoMarksRepository

class ToggleSubtitlesUseCase(
    private val playerRepository: PlayerRepository,
    private val videoMarksRepository: VideoMarksRepository,
) {
    /** @param isTyped false to only correct what is shown here */
    operator fun invoke(deviceId: String, playerName: String, isTyped: Boolean) {
        if (isTyped) playerRepository.type(deviceId, subtitlesKeyOf(playerName))
        videoMarksRepository.update(deviceId, playerName) { it.copy(hasSubtitles = !it.hasSubtitles) }
    }
}
