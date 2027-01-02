/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.update
import org.kde.kdeconnect.feature.media.domain.repository.VideoMarksRepository

class SetVideoModeUseCase(private val videoMarksRepository: VideoMarksRepository) {
    operator fun invoke(deviceId: String, playerName: String, isVideo: Boolean) =
        videoMarksRepository.update(deviceId, playerName) { it.copy(isVideo = isVideo) }
}
