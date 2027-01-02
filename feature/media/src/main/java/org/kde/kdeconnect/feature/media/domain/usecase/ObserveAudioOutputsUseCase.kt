/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.repository.AudioOutputRepository

class ObserveAudioOutputsUseCase(
    private val audioOutputRepository: AudioOutputRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device is gone or doesn't tell its outputs. */
    operator fun invoke(deviceId: String): Flow<List<AudioOutput>?> =
        audioOutputRepository.observeOutputs(deviceId).distinctUntilChanged().flowOn(dispatchers.io)
}
