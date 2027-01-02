/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand

sealed interface PlayerAction {
    data class SelectPlayer(val name: String) : PlayerAction
    data class Send(val command: PlayerCommand) : PlayerAction
    data class SetVideoMode(val isVideo: Boolean) : PlayerAction

    /** @param isTyped false to only correct what is shown here */
    data class ToggleSubtitles(val isTyped: Boolean) : PlayerAction

    /** @param isTyped false to only correct what is shown here */
    data class ToggleFullscreen(val isTyped: Boolean) : PlayerAction
    data class SetCinema(val isOn: Boolean) : PlayerAction
    data class SetLyricsOpen(val areOpen: Boolean) : PlayerAction
    data class OpenSheet(val sheet: PlayerSheet) : PlayerAction
    data object CloseSheet : PlayerAction

    /** Goes on in the phone. Once its page is open here, it stops there with [PauseThere]. */
    data object ContinueHere : PlayerAction
    data object PauseThere : PlayerAction
    data class PressVolumeKey(val isUp: Boolean) : PlayerAction
    data class SetOnScreen(val isOnScreen: Boolean) : PlayerAction
}
