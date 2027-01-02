/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.data.mapper

import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.PluginToolId
import org.kde.kdeconnect.core.picture.BitmapPicture
import org.kde.kdeconnect.feature.device.domain.model.Battery
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.NowPlaying
import org.kde.kdeconnect.feature.device.domain.model.PluginTool
import org.kde.kdeconnect.feature.device.domain.model.RestrictedPlugin
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.plugins.battery.BatteryPlugin
import org.kde.kdeconnect.plugins.connectivityreport.ConnectivityReportPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin

fun Device.toDetails(): DeviceDetails {
    val details = DeviceDetails(
        id = deviceId,
        name = name,
        type = deviceType,
        isReachable = isReachable,
        pairState = pairStatus,
        verificationKey = verificationKey,
    )
    if (!details.isPaired || !details.isReachable) return details

    val plugins = loadedPlugins.values.toList()
    return details.copy(
        battery = getPlugin<BatteryPlugin>()?.remoteBatteryInfo?.let { Battery(it.currentCharge, it.isCharging) },
        networkTypes = getPlugin<ConnectivityReportPlugin>()?.remoteConnectivityInfo?.values.orEmpty()
            .map { it.networkType }
            .filter { it.isNotEmpty() }
            .distinct(),
        nowPlaying = getPlugin<MprisPlugin>()?.findNowPlaying(),
        tools = plugins.flatMap { plugin ->
            plugin.getUiButtons().mapIndexed { index, button ->
                PluginTool(PluginToolId.ofButton(plugin.pluginKey, index), plugin.pluginKey, button.name)
            }
        },
        quickActions = plugins.flatMap { plugin ->
            plugin.getUiMenuEntries().mapIndexed { index, entry ->
                PluginTool(PluginToolId.ofMenuEntry(plugin.pluginKey, index), plugin.pluginKey, entry.name)
            }
        },
        restrictedPlugins = pluginsWithoutPermissions.values.toRestricted(this, isOptional = false) +
            pluginsWithoutOptionalPermissions.values.toRestricted(this, isOptional = true),
    )
}

private fun Collection<Plugin>.toRestricted(device: Device, isOptional: Boolean): List<RestrictedPlugin> =
    filter { device.isPluginEnabled(it.pluginKey) }
        .map { RestrictedPlugin(it.pluginKey, it.displayName, isOptional) }

/** The player that is playing, or the first one, unless it has nothing to play. */
private fun MprisPlugin.findNowPlaying(): NowPlaying? {
    val player = playingPlayer ?: getPlayerStatus(playerList.firstOrNull()) ?: return null
    if (player.title.isEmpty()) return null
    return NowPlaying(
        playerName = player.playerName,
        title = player.title,
        artist = player.artist,
        isPlaying = player.isPlaying,
        canPlayPause = if (player.isPlaying) player.isPauseAllowed else player.isPlayAllowed,
        // If it isn't here yet, this asks for it, and the player says when it arrives
        cover = runCatching { player.getAlbumArt() }.getOrNull()?.let(::BitmapPicture),
        coverUrl = player.albumArtUrl,
    )
}
