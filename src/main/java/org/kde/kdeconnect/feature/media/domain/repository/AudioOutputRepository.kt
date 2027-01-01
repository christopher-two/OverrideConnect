/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand

interface AudioOutputRepository {

    /** Emits null if the device is gone or doesn't tell its outputs. */
    fun observeOutputs(deviceId: String): Flow<List<AudioOutput>?>

    fun getOutputs(deviceId: String): List<AudioOutput>

    /** It's only queued here, so it never waits. */
    fun send(deviceId: String, outputId: String, command: AudioOutputCommand)
}
