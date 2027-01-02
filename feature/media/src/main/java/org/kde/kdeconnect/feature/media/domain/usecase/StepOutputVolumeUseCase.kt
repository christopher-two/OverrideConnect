/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import org.kde.kdeconnect.core.common.volume.DEFAULT_VOLUME_STEP
import org.kde.kdeconnect.core.common.volume.calculateNewVolume
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.repository.AudioOutputRepository

class StepOutputVolumeUseCase(private val audioOutputRepository: AudioOutputRepository) {
    /** Turns the output in use a bit up or down. */
    operator fun invoke(deviceId: String, isUp: Boolean) {
        val output = audioOutputRepository.getOutputs(deviceId).find { it.isInUse } ?: return
        val step = if (isUp) DEFAULT_VOLUME_STEP else -DEFAULT_VOLUME_STEP
        val volume = calculateNewVolume(output.volume, output.maxVolume, step)
        if (volume != output.volume) {
            audioOutputRepository.send(deviceId, output.id, AudioOutputCommand.SetVolume(volume))
        }
    }
}
