/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import org.kde.kdeconnect.core.designsystem.previews.KdePortraitThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.core.device.DeviceStatus
import org.kde.kdeconnect.core.ui.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.core.ui.transition.playerCoverKey
import org.kde.kdeconnect.core.ui.transition.sharedPlayerBounds
import org.kde.kdeconnect.feature.media.domain.guess.looksLikeVideo
import org.kde.kdeconnect.feature.media.domain.model.LyricsLookup
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogAction
import org.kde.kdeconnect.feature.media.presentation.catalog.CatalogState
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsAction
import org.kde.kdeconnect.feature.media.presentation.lyrics.LyricsState
import org.kde.kdeconnect.feature.media.presentation.music.MusicPlayer
import org.kde.kdeconnect.feature.media.presentation.player.components.PlayerTopBar
import org.kde.kdeconnect.feature.media.presentation.video.CinemaScreen
import org.kde.kdeconnect.feature.media.presentation.video.VideoPlayer
import org.kde.kdeconnect.feature.media.presentation.video.videoUiOf

/** The media remote: cover, controls and lyrics of what a computer is playing, or its video. */
@Composable
fun PlayerScreen(
    state: PlayerState,
    catalog: CatalogState,
    lyrics: LyricsState,
    onAction: (PlayerAction) -> Unit,
    onCatalogAction: (CatalogAction) -> Unit,
    onLyricsAction: (LyricsAction) -> Unit,
    onBack: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pictureModifier = Modifier.sharedPlayerBounds(playerCoverKey(state.deviceId), ShapeTokens.expressive)
    if (state.isCinema) {
        state.player?.let { player ->
            CinemaScreen(
                video = videoUiOf(state, player),
                onAction = onAction,
                modifier = modifier,
                pictureModifier = pictureModifier,
            )
        }
        return
    }

    val videoScroll = rememberScrollState()
    val videoSideScroll = rememberScrollState()
    var pickerShift by remember { mutableFloatStateOf(0f) }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            PlayerTopBar(
                state = state,
                onAction = onAction,
                onBack = onBack,
                pickerShift = pickerShift,
                scrolled = { maxOf(videoScroll.value, videoSideScroll.value) },
                // A series has its name right under the bar
                isTextBelow = catalog.info is MediaInfo.Series,
            )
        },
    ) { paddingValues ->
        PlayerModes(isVideo = state.isVideo) { isVideo, coverModifier ->
            val player = state.player
            if (isVideo && player != null) {
                VideoPlayer(
                    video = videoUiOf(state, player),
                    catalog = catalog,
                    onAction = onAction,
                    onCatalogAction = onCatalogAction,
                    paddingValues = paddingValues,
                    scroll = videoScroll,
                    sideScroll = videoSideScroll,
                    pictureModifier = pictureModifier.then(coverModifier),
                )
            } else {
                MusicPlayer(
                    state = state,
                    lyrics = lyrics,
                    onAction = onAction,
                    onLyricsAction = onLyricsAction,
                    onShare = onShare,
                    onPickerShift = { pickerShift = it },
                    modifier = Modifier.padding(paddingValues),
                    coverModifier = pictureModifier.then(coverModifier),
                )
            }
            DeviceDisconnectedOverlay(isReachable = state.isReachable, modifier = Modifier.padding(paddingValues))
        }
    }
}

/** Changing mode, the cover turns into the video's picture or back, and the rest fades across. */
@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayerModes(isVideo: Boolean, content: @Composable (isVideo: Boolean, coverModifier: Modifier) -> Unit) {
    SharedTransitionLayout(Modifier.fillMaxSize()) {
        val morph = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
        val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
        val appear = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
        val vanish = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        AnimatedContent(
            targetState = isVideo,
            transitionSpec = {
                (fadeIn(appear) + slideInVertically(slide) { it / 16 }) togetherWith fadeOut(vanish)
            },
            label = "playerMode",
        ) { shownIsVideo ->
            val coverModifier = Modifier.sharedBounds(
                sharedContentState = rememberSharedContentState("mode-cover"),
                animatedVisibilityScope = this,
                boundsTransform = BoundsTransform { _, _ -> morph },
                resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Crop),
                clipInOverlayDuringTransition = OverlayClip(ShapeTokens.expressive),
            )
            Box(Modifier.fillMaxSize()) { content(shownIsVideo, coverModifier) }
        }
    }
}

@KdePortraitThemePreviews
@Composable
private fun MusicPreview() = PlayerPreview(
    Player(name = "Spotify", title = "Song", artist = "Artist", album = "Album", lengthMs = 200_000, canSeek = true)
)

@KdePortraitThemePreviews
@Composable
private fun VideoPreview() = PlayerPreview(
    Player(name = "vlc", title = "A.Film.2024.1080p.mkv", lengthMs = 7_200_000, canSeek = true, volume = 60)
)

@Composable
private fun PlayerPreview(player: Player) {
    KdeTheme {
        PlayerScreen(
            state = PlayerState(
                deviceId = "a",
                remote = MediaRemote(
                    device = DeviceStatus("Laptop", isReachable = true),
                    players = listOf(player),
                    mainPlayerName = player.name,
                    stepMs = 10_000,
                    hasOutputs = true,
                    canType = true,
                    canOpenPages = true,
                ),
                playerName = player.name,
                isGuessedVideo = player.looksLikeVideo(),
            ),
            catalog = CatalogState(),
            lyrics = LyricsState(LyricsLookup.Off),
            onAction = {},
            onCatalogAction = {},
            onLyricsAction = {},
            onBack = {},
            onShare = {},
        )
    }
}
