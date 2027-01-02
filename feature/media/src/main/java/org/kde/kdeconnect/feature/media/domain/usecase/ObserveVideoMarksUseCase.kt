/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.media.domain.model.VideoMarks
import org.kde.kdeconnect.feature.media.domain.repository.VideoMarksRepository

class ObserveVideoMarksUseCase(private val videoMarksRepository: VideoMarksRepository) {
    operator fun invoke(deviceId: String, playerName: String): Flow<VideoMarks> =
        videoMarksRepository.observeMarks(deviceId, playerName)
}
