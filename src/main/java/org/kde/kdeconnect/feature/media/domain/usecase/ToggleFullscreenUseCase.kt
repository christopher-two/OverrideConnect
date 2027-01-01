/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository
import org.kde.kdeconnect.feature.media.domain.repository.VideoMarksRepository

class ToggleFullscreenUseCase(
    private val playerRepository: PlayerRepository,
    private val videoMarksRepository: VideoMarksRepository,
) {
    /** @param isTyped false to only correct what is shown here */
    operator fun invoke(deviceId: String, playerName: String, isTyped: Boolean) {
        if (isTyped) playerRepository.type(deviceId, FULLSCREEN_KEY)
        videoMarksRepository.update(deviceId, playerName) { it.copy(isFullscreen = !it.isFullscreen) }
    }

    private companion object {
        const val FULLSCREEN_KEY = "f"
    }
}
