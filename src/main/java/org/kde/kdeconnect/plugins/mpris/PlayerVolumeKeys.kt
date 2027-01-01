/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import org.kde.kdeconnect.helpers.DEFAULT_MAX_VOLUME
import org.kde.kdeconnect.helpers.DEFAULT_VOLUME_STEP
import org.kde.kdeconnect.helpers.calculateNewVolume
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.plugins.systemvolume.getDefaultSink

/** What the volume keys do while the player is on screen. */
class PlayerVolumeKeys(private val volumePlugin: SystemVolumePlugin?) {
    var player: MprisPlugin.MprisPlayer? = null

    /** While the computer's outputs are open the keys move the default one, not the player. */
    var outputsShown = false

    fun press(up: Boolean) {
        if (!outputsShown) {
            val player = player ?: return
            val step = if (up) DEFAULT_VOLUME_STEP else -DEFAULT_VOLUME_STEP
            val newVolume = calculateNewVolume(player.volume, DEFAULT_MAX_VOLUME, step)
            if (player.volume != newVolume) {
                player.sendSetVolume(newVolume)
            }
        } else {
            val volumePlugin = volumePlugin ?: return
            val defaultSink = getDefaultSink(volumePlugin) ?: return
            val newVolume = calculateNewVolume(defaultSink.volume, defaultSink.maxVolume, if (up) 5 else -5)
            if (defaultSink.volume != newVolume) {
                volumePlugin.sendVolume(defaultSink.name, newVolume)
            }
        }
    }
}
