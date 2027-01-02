/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import android.content.Context
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.LocalDeviceType
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observePluginChanges
import org.kde.kdeconnect.core.device.observeStatus
import org.kde.kdeconnect.feature.media.data.mapper.toLoopStatus
import org.kde.kdeconnect.feature.media.data.mapper.toPlayer
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository
import org.kde.kdeconnect.plugins.R
import org.kde.kdeconnect.plugins.mpris.VideoAddress
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.plugins.mpris.MprisMediaSession
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlayer
import org.kde.kdeconnect.plugins.mpris.observePlayers
import org.kde.kdeconnect.plugins.share.SharePlugin
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin

class PlayerRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
    private val mediaSession: MprisMediaSession,
    private val deviceType: LocalDeviceType,
) : PlayerRepository {

    override fun getRemote(deviceId: String): MediaRemote? = pluginOf(deviceId)?.let { plugin ->
        plugin.toRemote(DeviceStatus(plugin.device.name, plugin.device.isReachable))
    }

    /** The plugin is another one each time it's turned off and on. */
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeRemote(deviceId: String): Flow<MediaRemote?> {
        val device = pluginOf(deviceId)?.device ?: return flowOf(null)
        return device.observePluginChanges().flatMapLatest {
            device.getPlugin<MprisPlugin>()?.observe() ?: flowOf(null)
        }
    }

    private fun MprisPlugin.observe(): Flow<MediaRemote> = combine(
        device.observeStatus(),
        observePlayers(),
        preferences.observeKeys(setOf(context.getString(R.string.mpris_time_key))),
    ) { status, _, _ -> toRemote(status) }

    private fun MprisPlugin.toRemote(status: DeviceStatus): MediaRemote {
        val players = playerList.mapNotNull(::getPlayerStatus).map(MprisPlayer::toPlayer)
        return MediaRemote(
            device = status,
            players = players,
            mainPlayerName = playingPlayer?.playerName ?: players.firstOrNull()?.name,
            stepMs = readStep(),
            hasOutputs = device.getPlugin<SystemVolumePlugin>() != null,
            canType = device.getPlugin<MousePadPlugin>()?.isKeyboardEnabled == true,
            canOpenPages = device.getPlugin<SharePlugin>() != null,
        )
    }

    /** It's kept in microseconds, the unit of the protocol. */
    private fun MprisPlugin.readStep(): Long {
        val default = context.getString(R.string.mpris_time_default)
        val saved = preferences.getString(context.getString(R.string.mpris_time_key), default)
        return (saved?.toLongOrNull() ?: DEFAULT_STEP_US) / US_PER_MS
    }

    override fun send(deviceId: String, playerName: String, command: PlayerCommand) {
        val player = playerOf(deviceId, playerName) ?: return
        when (command) {
            PlayerCommand.PlayPause -> player.sendPlayPause()
            PlayerCommand.Pause -> player.sendPause()
            PlayerCommand.Stop -> player.sendStop()
            PlayerCommand.Previous -> player.sendPrevious()
            PlayerCommand.Next -> player.sendNext()
            is PlayerCommand.SeekTo -> player.sendSetPosition(command.positionMs.toInt())
            is PlayerCommand.SeekBy -> player.sendSeek((command.offsetMs * US_PER_MS).toInt())
            is PlayerCommand.SetVolume -> player.sendSetVolume(command.volume)
            is PlayerCommand.SetShuffle -> player.sendSetShuffle(command.isOn)
            is PlayerCommand.SetLoop -> player.sendSetLoopStatus(command.mode.toLoopStatus())
        }
    }

    override fun select(deviceId: String, playerName: String) {
        playerOf(deviceId, playerName)?.takeIf { it.isPlaying }?.let(mediaSession::playerSelected)
    }

    override fun setOnScreen(deviceId: String, isOnScreen: Boolean) {
        pluginOf(deviceId)?.isPlayerOnScreen = isOnScreen
    }

    override fun getContinueUrl(deviceId: String, playerName: String): String? {
        val player = playerOf(deviceId, playerName) ?: return null
        return player.getHttpUrl()?.let { VideoAddress.toAddressAt(it, player.position, deviceType.isTv) }
    }

    override fun type(deviceId: String, key: String) {
        deviceRepository.getPlugin<MousePadPlugin>(deviceId)?.sendText(key)
    }

    override fun openPage(deviceId: String, url: String) {
        deviceRepository.getPlugin<SharePlugin>(deviceId)?.sendUrls(listOf(url))
    }

    private fun pluginOf(deviceId: String): MprisPlugin? = deviceRepository.getPlugin(deviceId)

    private fun playerOf(deviceId: String, playerName: String): MprisPlayer? =
        pluginOf(deviceId)?.getPlayerStatus(playerName)

    private companion object {
        const val US_PER_MS = 1_000L
        const val DEFAULT_STEP_US = 10_000_000L
    }
}
