/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.music

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import org.kde.kdeconnect.feature.media.domain.model.PlaybackPosition
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.feature.media.presentation.format.lyricsShareText
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsAction
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsState
import org.kde.kdeconnect.feature.media.presentation.lyrics.components.LyricsCard
import org.kde.kdeconnect.feature.media.presentation.music.components.MusicButtons
import org.kde.kdeconnect.feature.media.presentation.music.components.MusicCover
import org.kde.kdeconnect.feature.media.presentation.music.components.MusicHalo
import org.kde.kdeconnect.feature.media.presentation.music.components.MusicProgress
import org.kde.kdeconnect.feature.media.presentation.music.components.MusicTitle
import org.kde.kdeconnect.feature.media.presentation.music.components.MusicTransport
import org.kde.kdeconnect.feature.media.presentation.player.PlayerAction
import org.kde.kdeconnect.feature.media.presentation.player.PlayerSheet
import org.kde.kdeconnect.feature.media.presentation.player.PlayerState
import org.kde.kdeconnect.feature.media.presentation.player.components.VolumeRow
import org.kde.kdeconnect.feature.media.presentation.player.components.rememberPlaybackClock
import org.kde.kdeconnect.feature.media.presentation.player.layout.PlayerLayout
import org.kde.kdeconnect.feature.media.presentation.player.layout.isWidePlayer
import org.kde.kdeconnect.feature.media.presentation.player.layout.phoneFrames
import org.kde.kdeconnect.feature.media.presentation.player.layout.wideFrames
import org.kde.kdeconnect.feature.media.presentation.shapes.coverLookFor

/** The cover, the controls and the lyrics of a song. */
@Composable
internal fun MusicPlayer(
    state: PlayerState,
    lyrics: LyricsState,
    onAction: (PlayerAction) -> Unit,
    onLyricsAction: (LyricsAction) -> Unit,
    onShare: (String) -> Unit,
    onPickerShift: (Float) -> Unit,
    modifier: Modifier = Modifier,
    coverModifier: Modifier = Modifier,
) {
    val player = state.player
    val openness = remember { Animatable(if (state.areLyricsOpen) 1f else 0f) }
    LaunchedEffect(state.areLyricsOpen) {
        openness.animateTo(if (state.areLyricsOpen) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = 300f))
    }
    val clock = rememberPlaybackClock(player?.position ?: PlaybackPosition(0, 0))
    var dragged by remember { mutableStateOf<Long?>(null) }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val width = maxWidth.value
        val height = maxHeight.value
        val isWide = isWidePlayer(width, height)
        val fontScale = LocalDensity.current.fontScale
        val closed = if (isWide) {
            wideFrames(width, height, fontScale)
        } else {
            phoneFrames(width, height, fontScale, openLyrics = false)
        }
        val opened = if (isWide) closed else phoneFrames(width, height, fontScale, openLyrics = true)

        // With two columns the player picker sits over the left one, not in the middle of the screen
        val shift = if (isWide) closed.cover.x + closed.cover.width / 2 - width / 2 else 0f
        SideEffect { onPickerShift(shift) }

        val scrollState = rememberScrollState()
        LaunchedEffect(state.areLyricsOpen) {
            if (state.areLyricsOpen) scrollState.animateScrollTo(0)
        }
        BackHandler(enabled = state.areLyricsOpen && !isWide) { onAction(PlayerAction.SetLyricsOpen(false)) }

        val isPlaying = player?.isPlaying == true
        val look = remember(player?.title, player?.artist) {
            coverLookFor(player?.title.orEmpty(), player?.artist.orEmpty())
        }
        val onSeek: (Long) -> Unit = { onAction(PlayerAction.Send(PlayerCommand.SeekTo(it))) }
        PlayerLayout(
            closed = closed,
            opened = opened,
            openness = { if (isWide) 0f else openness.value },
            modifier = Modifier.verticalScroll(scrollState, enabled = isWide || !state.areLyricsOpen),
            halo = { MusicHalo(look = look, isPlaying = isPlaying) },
            cover = {
                MusicCover(
                    cover = player?.cover,
                    look = look,
                    isPlaying = isPlaying,
                    isFullSize = isPlaying || state.areLyricsOpen,
                    modifier = coverModifier,
                )
            },
            title = {
                MusicTitle(
                    player = player,
                    openness = if (isWide) 0f else openness.value.coerceIn(0f, 1f),
                    onShare = onShare,
                )
            },
            progress = {
                if (player?.canSeek == true) {
                    MusicProgress(
                        player = player,
                        position = clock,
                        dragged = dragged,
                        onDrag = { dragged = it },
                        onSeek = onSeek,
                    )
                }
            },
            transport = { MusicTransport(player = player, onAction = onAction) },
            secondary = {
                if (player != null) {
                    MusicButtons(player = player, stepMs = state.remote?.stepMs ?: 0, onAction = onAction)
                }
            },
            volume = {
                VolumeRow(
                    volume = player?.volume,
                    onVolumeChange = { onAction(PlayerAction.Send(PlayerCommand.SetVolume(it))) },
                    onOpenOutputs = { onAction(PlayerAction.OpenSheet(PlayerSheet.Outputs)) }
                        .takeIf { state.remote?.hasOutputs == true },
                )
            },
            lyrics = {
                LyricsCard(
                    state = lyrics,
                    position = { dragged ?: clock() },
                    // With two columns the panel is always open
                    openness = { if (isWide) 1f else openness.value.coerceIn(0f, 1f) },
                    isWide = isWide,
                    onAction = onLyricsAction,
                    onOpenChange = { onAction(PlayerAction.SetLyricsOpen(it)) },
                    onSeek = onSeek.takeIf { player?.canSeek == true },
                    onShare = lyricsShareText(player?.title.orEmpty(), player?.artist.orEmpty(), lyrics.lyrics)
                        ?.let { text -> { onShare(text) } },
                )
            },
        )
    }
}
