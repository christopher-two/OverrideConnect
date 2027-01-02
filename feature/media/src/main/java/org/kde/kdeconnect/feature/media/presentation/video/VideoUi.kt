/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.video

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.feature.media.R
import org.kde.kdeconnect.feature.media.domain.guess.cleanTitle
import org.kde.kdeconnect.feature.media.domain.model.MediaSite
import org.kde.kdeconnect.feature.media.domain.model.MediaTitle
import org.kde.kdeconnect.feature.media.domain.model.PlaybackPosition
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.PlayerState

/** What the video screens show. Times are in milliseconds. */
internal data class VideoUi(
    val title: MediaTitle,
    /** Where it's playing. */
    val source: String,
    val picture: Picture?,
    val position: PlaybackPosition,
    val lengthMs: Long,
    val stepSeconds: Int,
    val canSeek: Boolean,
    val canPlayPause: Boolean,
    val canGoPrevious: Boolean,
    val canGoNext: Boolean,
    /** Null if it can't be changed. */
    val volume: Int?,
    val hasOutputs: Boolean,
    /** Whether there is a page to go on with in the phone. */
    val canContinueHere: Boolean,
    /** Subtitles and full screen are typed on the computer, which needs its remote input. */
    val canType: Boolean,
    val hasSubtitles: Boolean,
    val isFullscreen: Boolean,
) {
    val isPlaying: Boolean
        get() = position.isPlaying

    private val rate: Double
        get() = position.rate.takeIf { it > 0 } ?: 1.0

    /** How long it will take to end, which isn't what is left of it when it plays faster. */
    fun timeLeft(nowMs: Long): Long = ((lengthMs - nowMs).coerceIn(0, lengthMs.coerceAtLeast(0)) / rate).toLong()
}

@Composable
internal fun videoUiOf(state: PlayerState, player: Player): VideoUi {
    val title = cleanTitle(player.title)
    val source = if (title.isFile) {
        listOfNotNull(title.year, stringResource(R.string.mpris_file_in, player.name))
    } else {
        listOfNotNull(player.artist.ifEmpty { null }, MediaSite.of(player.url)?.siteName ?: player.name)
    }
    return VideoUi(
        title = title,
        source = source.joinToString(" · "),
        picture = player.cover,
        position = player.position,
        lengthMs = player.lengthMs,
        stepSeconds = ((state.remote?.stepMs ?: 0) / 1_000).toInt(),
        canSeek = player.canSeek,
        canPlayPause = player.canPlayPause,
        canGoPrevious = player.canGoPrevious,
        canGoNext = player.canGoNext,
        volume = player.volume,
        hasOutputs = state.remote?.hasOutputs == true,
        canContinueHere = player.webUrl != null,
        canType = state.remote?.canType == true,
        hasSubtitles = state.marks.hasSubtitles,
        isFullscreen = state.marks.isFullscreen,
    )
}

/** Jumps as far as its buttons say. */
internal fun VideoUi.stepAction(isForward: Boolean): PlayerAction {
    val step = stepSeconds * 1_000L
    return PlayerAction.Send(PlayerCommand.SeekBy(if (isForward) step else -step))
}
