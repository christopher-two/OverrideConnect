/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand

interface PlayerRepository {

    /** What is known right now, all of it in memory. Null if the device is gone or has no players to control. */
    fun getRemote(deviceId: String): MediaRemote?

    /** Emits null if the device is gone or has no players to control. */
    fun observeRemote(deviceId: String): Flow<MediaRemote?>

    // Packets are only queued here, so none of these wait

    fun send(deviceId: String, playerName: String, command: PlayerCommand)

    /** Makes it the one that the notification of the phone controls. */
    fun select(deviceId: String, playerName: String)

    /** While it's on screen, the phone doesn't offer to go on watching when it stops. */
    fun setOnScreen(deviceId: String, isOnScreen: Boolean)

    /** The address to go on from the same moment in the phone, or null if it isn't a web page. */
    fun getContinueUrl(deviceId: String, playerName: String): String?

    /** Presses a key in the other device. */
    fun type(deviceId: String, key: String)

    /** Opens a web page in the other device. */
    fun openPage(deviceId: String, url: String)
}
