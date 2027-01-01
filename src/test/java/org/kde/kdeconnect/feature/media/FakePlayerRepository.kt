/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.domain.repository.PlayerRepository

class FakePlayerRepository(remote: MediaRemote?) : PlayerRepository {

    val remote = MutableStateFlow(remote)
    val sent = mutableListOf<Pair<String, PlayerCommand>>()
    val selected = mutableListOf<String>()
    val typed = mutableListOf<String>()
    val opened = mutableListOf<String>()
    var isOnScreen = false
    var continueUrl: String? = null

    override fun getRemote(deviceId: String): MediaRemote? = remote.value

    override fun observeRemote(deviceId: String): Flow<MediaRemote?> = remote

    override fun send(deviceId: String, playerName: String, command: PlayerCommand) {
        sent += playerName to command
    }

    override fun select(deviceId: String, playerName: String) {
        selected += playerName
    }

    override fun setOnScreen(deviceId: String, isOnScreen: Boolean) {
        this.isOnScreen = isOnScreen
    }

    override fun getContinueUrl(deviceId: String, playerName: String): String? = continueUrl

    override fun type(deviceId: String, key: String) {
        typed += key
    }

    override fun openPage(deviceId: String, url: String) {
        opened += url
    }
}
