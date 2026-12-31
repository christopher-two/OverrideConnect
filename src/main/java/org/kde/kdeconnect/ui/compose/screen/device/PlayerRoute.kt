/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose.screen.device

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.plugins.mpris.MprisNowPlayingScreen
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.kde.kdeconnect.plugins.mpris.PlayerVolumeKeys
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.ui.MainActivity

/** The player opened from the device screen, inside the same activity so the two can morph into each other. */
@Composable
fun PlayerRoute(deviceId: String, playerName: String, onBack: () -> Unit) {
    val plugin = remember(deviceId) { KdeConnect.getInstance().getDevicePlugin<MprisPlugin>(deviceId) }
    if (plugin == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val volumePlugin = remember(plugin) { plugin.device.getPlugin<SystemVolumePlugin>() }
    val keys = remember(plugin) { PlayerVolumeKeys(volumePlugin) }
    val activity = LocalActivity.current as? MainActivity
    DisposableEffect(activity, keys) {
        val handler: (Boolean) -> Unit = keys::press
        activity?.volumeKeyHandler = handler
        onDispose {
            if (activity?.volumeKeyHandler === handler) activity.volumeKeyHandler = null
        }
    }

    val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
    MprisNowPlayingScreen(
        plugin = plugin,
        initialPlayerName = playerName,
        onTargetPlayerChanged = { keys.player = it },
        isReachable = isReachable,
        onBack = onBack,
        volumePlugin = volumePlugin,
        onOutputsShownChange = { keys.outputsShown = it },
        onVolumeKey = keys::press,
        transitionId = deviceId,
    )
}
