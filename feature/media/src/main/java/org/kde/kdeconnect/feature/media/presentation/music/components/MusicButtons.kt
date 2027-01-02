/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.model.LoopMode
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.components.PlayerButton
import org.kde.kdeconnect.feature.media.presentation.player.components.PlayerButtonRow

/** Only what the player can do. */
@Composable
internal fun MusicButtons(player: Player, stepMs: Long, onAction: (PlayerAction) -> Unit) {
    fun send(command: PlayerCommand) = onAction(PlayerAction.Send(command))
    val shuffleLabel = stringResource(R.string.mpris_shuffle)
    val loopLabel = stringResource(R.string.mpris_loop)
    val buttons = listOfNotNull(
        player.isShuffling?.let { isOn ->
            PlayerButton(if (isOn) AppIcons.ShuffleOn else AppIcons.Shuffle, shuffleLabel, isChecked = isOn) {
                send(PlayerCommand.SetShuffle(!isOn))
            }
        },
        PlayerButton(AppIcons.FastRewind, stringResource(R.string.mpris_rew)) { send(PlayerCommand.SeekBy(-stepMs)) }
            .takeIf { player.canSeek },
        PlayerButton(AppIcons.Stop, stringResource(R.string.mpris_stop)) { send(PlayerCommand.Stop) }
            .takeIf { player.canStop },
        PlayerButton(AppIcons.FastForward, stringResource(R.string.mpris_ff)) { send(PlayerCommand.SeekBy(stepMs)) }
            .takeIf { player.canSeek },
        player.loopMode?.let { mode ->
            val icon = when (mode) {
                LoopMode.Off -> AppIcons.Repeat
                LoopMode.Track -> AppIcons.RepeatOne
                LoopMode.Playlist -> AppIcons.RepeatOn
            }
            PlayerButton(icon, loopLabel, isChecked = mode != LoopMode.Off) { send(PlayerCommand.SetLoop(mode.next)) }
        },
    )
    PlayerButtonRow(buttons)
}
