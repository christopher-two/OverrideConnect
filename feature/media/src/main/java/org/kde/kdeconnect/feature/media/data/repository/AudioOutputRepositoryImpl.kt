/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.feature.media.data.mapper.toAudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutput
import org.kde.kdeconnect.feature.media.domain.model.AudioOutputCommand
import org.kde.kdeconnect.feature.media.domain.repository.AudioOutputRepository
import org.kde.kdeconnect.plugins.systemvolume.Sink
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.plugins.systemvolume.observeSinks

class AudioOutputRepositoryImpl(private val deviceRepository: DeviceRepository) : AudioOutputRepository {

    override fun observeOutputs(deviceId: String): Flow<List<AudioOutput>?> {
        val plugin = pluginOf(deviceId) ?: return flowOf(null)
        return plugin.observeSinks().onStart { plugin.requestSinkList() }.map { plugin.toAudioOutputs() }
    }

    override fun getOutputs(deviceId: String): List<AudioOutput> = pluginOf(deviceId)?.toAudioOutputs().orEmpty()

    override fun send(deviceId: String, outputId: String, command: AudioOutputCommand) {
        val plugin = pluginOf(deviceId) ?: return
        when (command) {
            is AudioOutputCommand.SetVolume -> plugin.sendVolume(outputId, command.volume)
            is AudioOutputCommand.SetMuted -> plugin.sendMute(outputId, command.isMuted)
            AudioOutputCommand.Use -> plugin.sendEnable(outputId)
        }
    }

    private fun SystemVolumePlugin.toAudioOutputs(): List<AudioOutput> = sinks.map(Sink::toAudioOutput)

    private fun pluginOf(deviceId: String): SystemVolumePlugin? = deviceRepository.getPlugin(deviceId)
}
