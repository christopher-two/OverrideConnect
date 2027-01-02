/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device

import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.NowPlaying
import org.kde.kdeconnect.feature.device.domain.model.PluginTool

fun deviceDetails(
    isReachable: Boolean = true,
    pairState: PairState = PairState.Paired,
    nowPlaying: NowPlaying? = null,
    tools: List<PluginTool> = emptyList(),
) = DeviceDetails(
    id = "a",
    name = "Laptop",
    type = DeviceType.LAPTOP,
    isReachable = isReachable,
    pairState = pairState,
    nowPlaying = nowPlaying,
    tools = tools,
)

fun nowPlaying(playerName: String = "vlc") = NowPlaying(
    playerName = playerName,
    title = "Title",
    artist = "Artist",
    isPlaying = true,
    canPlayPause = true,
)

fun tool(pluginKey: String) = PluginTool(id = "button/$pluginKey/0", pluginKey = pluginKey, name = pluginKey)
