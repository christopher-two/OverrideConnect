/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.repository.AudioOutputRepository

class FakeAudioOutputRepository(outputs: List<AudioOutput>? = null) : AudioOutputRepository {

    val outputs = MutableStateFlow(outputs)
    val sent = mutableListOf<Pair<String, AudioOutputCommand>>()

    override fun observeOutputs(deviceId: String): Flow<List<AudioOutput>?> = outputs

    override fun getOutputs(deviceId: String): List<AudioOutput> = outputs.value.orEmpty()

    override fun send(deviceId: String, outputId: String, command: AudioOutputCommand) {
        sent += outputId to command
    }
}
