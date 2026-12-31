/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.os.Bundle
import android.view.KeyEvent
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.kde.kdeconnect.KdeConnect
import org.kde.kdeconnect.base.ComposeActivity
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin

class MprisActivity : ComposeActivity() {

    private lateinit var plugin: MprisPlugin
    private var volumeKeys: PlayerVolumeKeys? = null

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                volumeKeys?.press(true)
                true
            }

            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                volumeKeys?.press(false)
                true
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN -> true
            else -> super.onKeyUp(keyCode, event)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        plugin = KdeConnect.getInstance().getDevicePlugin<MprisPlugin>(intent.getStringExtra(EXTRA_DEVICE_ID))
            ?: return finish()
        val initialPlayer = intent.getStringExtra(EXTRA_PLAYER) ?: ""
        intent.removeExtra(EXTRA_PLAYER)
        val volumePlugin = plugin.device.getPlugin<SystemVolumePlugin>()
        val keys = PlayerVolumeKeys(volumePlugin).also { volumeKeys = it }

        setComposeContent {
            val isReachable by plugin.device.isReachableFlow.collectAsStateWithLifecycle()
            MprisNowPlayingScreen(
                plugin = plugin,
                initialPlayerName = initialPlayer,
                onTargetPlayerChanged = { keys.player = it },
                isReachable = isReachable,
                onBack = { finish() },
                volumePlugin = volumePlugin,
                onOutputsShownChange = { keys.outputsShown = it },
                onVolumeKey = keys::press,
            )
        }
    }

    companion object {
        const val EXTRA_DEVICE_ID: String = "deviceId"
        const val EXTRA_PLAYER: String = "player"
        const val MENU_OPEN_SETTINGS: Int = 1
        const val MENU_OPEN_URL: Int = 2
    }
}
