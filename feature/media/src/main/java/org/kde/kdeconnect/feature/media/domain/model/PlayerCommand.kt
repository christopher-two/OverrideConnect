/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

sealed interface PlayerCommand {
    data object PlayPause : PlayerCommand
    data object Pause : PlayerCommand
    data object Stop : PlayerCommand
    data object Previous : PlayerCommand
    data object Next : PlayerCommand
    data class SeekTo(val positionMs: Long) : PlayerCommand
    data class SeekBy(val offsetMs: Long) : PlayerCommand
    data class SetVolume(val volume: Int) : PlayerCommand
    data class SetShuffle(val isOn: Boolean) : PlayerCommand
    data class SetLoop(val mode: LoopMode) : PlayerCommand
}
