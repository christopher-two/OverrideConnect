/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.repository.AudioOutputRepository

class SendAudioOutputCommandUseCase(private val audioOutputRepository: AudioOutputRepository) {
    operator fun invoke(deviceId: String, outputId: String, command: AudioOutputCommand) =
        audioOutputRepository.send(deviceId, outputId, command)
}
