/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.sp
import androidx.core.graphics.scale
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.kde.kdeconnect.plugins.mpris.catalog.CatalogState
import org.kde.kdeconnect.plugins.mpris.catalog.CatalogStore
import org.kde.kdeconnect.plugins.mpris.catalog.Film
import org.kde.kdeconnect.plugins.mpris.catalog.FilmSheet
import org.kde.kdeconnect.plugins.mpris.catalog.catalogAvailable
import org.kde.kdeconnect.plugins.mpris.catalog.MediaInfo
import org.kde.kdeconnect.plugins.mpris.catalog.Pick
import org.kde.kdeconnect.plugins.mpris.catalog.PickScreen
import org.kde.kdeconnect.plugins.mpris.catalog.PickStart
import org.kde.kdeconnect.plugins.mpris.catalog.guessMedia
import org.kde.kdeconnect.plugins.mpris.catalog.pickKey
import org.kde.kdeconnect.plugins.mpris.catalog.pickStart
import org.kde.kdeconnect.plugins.mpris.catalog.pictureUrl
import org.kde.kdeconnect.plugins.mpris.catalog.rememberCatalogState
import org.kde.kdeconnect.plugins.mpris.catalog.rememberPicture
import org.kde.kdeconnect.plugins.mpris.video.CatalogActions
import org.kde.kdeconnect.plugins.share.SharePlugin
import org.kde.kdeconnect.helpers.DefaultPreferences
import org.kde.kdeconnect.helpers.VideoUrlsHelper
import org.kde.kdeconnect.plugins.mousepad.MousePadPlugin
import org.kde.kdeconnect.plugins.mpris.MprisPlugin.MprisPlayer
import org.kde.kdeconnect.plugins.mpris.lyrics.Lyrics
import org.kde.kdeconnect.plugins.mpris.lyrics.LyricsConsent
import org.kde.kdeconnect.plugins.mpris.lyrics.LyricsRepository
import org.kde.kdeconnect.plugins.mpris.lyrics.SongKey
import org.kde.kdeconnect.plugins.mpris.player.ActionRow
import org.kde.kdeconnect.plugins.mpris.player.ConnectedAction
import org.kde.kdeconnect.plugins.mpris.player.ConnectedIconButtons
import org.kde.kdeconnect.plugins.mpris.player.CoverSeeds
import org.kde.kdeconnect.plugins.mpris.player.LyricsPanel
import org.kde.kdeconnect.plugins.mpris.player.LyricsPeek
import org.kde.kdeconnect.plugins.mpris.player.LyricsTab
import org.kde.kdeconnect.plugins.mpris.player.LyricsUiState
import org.kde.kdeconnect.plugins.mpris.player.PEEK_TAB_HEIGHT
import org.kde.kdeconnect.plugins.mpris.player.PlayerAction
import org.kde.kdeconnect.plugins.mpris.player.PlayerBottomSheet
import org.kde.kdeconnect.plugins.mpris.player.PlayerLayout
import org.kde.kdeconnect.plugins.mpris.player.PlayerSideSheet
import org.kde.kdeconnect.plugins.mpris.player.SIDE_SHEET_MIN_WIDTH_DP
import org.kde.kdeconnect.plugins.mpris.player.TransportGroup
import org.kde.kdeconnect.plugins.mpris.player.VolumeRow
import org.kde.kdeconnect.plugins.mpris.player.WavySeekBar
import org.kde.kdeconnect.plugins.mpris.player.coverLookFor
import org.kde.kdeconnect.plugins.mpris.player.flowerOutline
import org.kde.kdeconnect.plugins.mpris.player.isWidePlayer
import org.kde.kdeconnect.plugins.mpris.player.lyricsShareText
import org.kde.kdeconnect.plugins.mpris.player.phoneFrames
import org.kde.kdeconnect.plugins.mpris.player.rememberMorphingShape
import org.kde.kdeconnect.plugins.mpris.player.shareText
import org.kde.kdeconnect.plugins.mpris.player.songShareText
import org.kde.kdeconnect.plugins.mpris.player.squircleOutline
import org.kde.kdeconnect.plugins.mpris.player.wideFrames
import org.kde.kdeconnect.plugins.mpris.video.CinemaScreen
import org.kde.kdeconnect.plugins.mpris.video.VideoActions
import org.kde.kdeconnect.plugins.mpris.video.VideoKeyMarks
import org.kde.kdeconnect.plugins.mpris.video.VideoModeChoices
import org.kde.kdeconnect.plugins.mpris.video.VideoScreen
import org.kde.kdeconnect.plugins.mpris.video.VideoUi
import org.kde.kdeconnect.plugins.mpris.video.cleanTitle
import org.kde.kdeconnect.plugins.mpris.video.isMusicApp
import org.kde.kdeconnect.plugins.mpris.video.looksLikeVideo
import org.kde.kdeconnect.plugins.mpris.video.siteName
import org.kde.kdeconnect.plugins.mpris.video.subtitleKey
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumePlugin
import org.kde.kdeconnect.plugins.systemvolume.SystemVolumeScreen
import org.kde.kdeconnect.ui.compose.CoverTheme
import org.kde.kdeconnect.ui.compose.KdeDropdownMenu
import org.kde.kdeconnect.ui.compose.KdeMenuItem
import org.kde.kdeconnect.ui.compose.components.DeviceDisconnectedOverlay
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.playerContainerKey
import org.kde.kdeconnect.ui.compose.playerCoverKey
import org.kde.kdeconnect.ui.compose.preferences.rememberBooleanPreference
import org.kde.kdeconnect.ui.compose.preferences.rememberPreferencesVersion
import org.kde.kdeconnect.ui.compose.screen.pluginsettings.MprisPluginSettingsScreen
import org.kde.kdeconnect.ui.compose.sharedPlayerBounds
import org.kde.kdeconnect_tp.R

private fun remainingToProgress(remaining: Duration): String = "-" + durationToProgress(remaining)

internal fun durationToProgress(millis: Long): String = durationToProgress(millis.milliseconds)

private fun durationToProgress(duration: Duration): String = buildString {
    val length = duration.inWholeSeconds
    var minutes = length / 60
    if (minutes >= 60) {
        val hours = minutes / 60
        minutes %= 60
        append(hours)
        append(':')
        if (minutes < 10) append('0')
    }
    append(minutes)
    append(':')
    val seconds = (length % 60)
    if (seconds < 10) append('0')
    append(seconds)
}

/** Shared so that lyrics already looked up survive leaving the screen. */
private val lyricsRepository = LyricsRepository()

/** The media remote: cover, controls and lyrics of what a computer is playing. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)
@Composable
fun MprisNowPlayingScreen(
    plugin: MprisPlugin,
    initialPlayerName: String,
    onTargetPlayerChanged: (MprisPlayer?) -> Unit,
    isReachable: Boolean,
    onBack: () -> Unit,
    volumePlugin: SystemVolumePlugin?,
    onOutputsShownChange: (Boolean) -> Unit,
    onVolumeKey: (up: Boolean) -> Unit,
    transitionId: String? = null,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var refreshState by remember { mutableIntStateOf(0) }
    var playerList by remember { mutableStateOf(plugin.playerList) }
    var targetPlayerName by rememberSaveable { mutableStateOf(initialPlayerName) }
    var targetPlayer by remember { mutableStateOf(plugin.getPlayerStatus(initialPlayerName)) }
    var showRemainingTime by rememberSaveable { mutableStateOf(false) }
    var showPlayerMenu by remember { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf<PlayerSheet?>(null) }
    var lyricsOpen by rememberSaveable { mutableStateOf(false) }
    var draggingPosition by remember { mutableStateOf(false) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var positionMs by remember { mutableLongStateOf(0L) }
    // With two columns the player picker sits over the left one, not in the middle of the screen
    var chipShift by remember { mutableFloatStateOf(0f) }

    fun selectPlayer(name: String) {
        targetPlayerName = name
        val player = plugin.getPlayerStatus(name)
        targetPlayer = player
        if (player?.isPlaying == true) {
            MprisMediaSession.instance.playerSelected(player)
        }
    }

    fun syncPlayers() {
        val list = plugin.playerList
        playerList = list
        var current = targetPlayer
        if (current == null || current.playerName !in list) {
            current = if (targetPlayerName.isNotEmpty() && targetPlayerName in list) {
                plugin.getPlayerStatus(targetPlayerName)
            } else {
                plugin.playingPlayer ?: plugin.getPlayerStatus(list.firstOrNull())
            }
            targetPlayer = current
            if (current != null) targetPlayerName = current.playerName
        }
    }

    DisposableEffect(plugin) {
        val statusHandler: () -> Unit = {
            mainHandler.post { refreshState++ }
        }
        val listHandler: () -> Unit = {
            mainHandler.post {
                syncPlayers()
                refreshState++
            }
        }
        plugin.setPlayerListUpdatedHandler("activity", listHandler)
        plugin.setPlayerStatusUpdatedHandler("activity", statusHandler)
        syncPlayers()
        onDispose {
            plugin.removePlayerListUpdatedHandler("activity")
            plugin.removePlayerStatusUpdatedHandler("activity")
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    // Also cleared when the screen goes away inside an activity that stays
    LifecycleResumeEffect(plugin) {
        plugin.isControlActivityVisible = true
        onPauseOrDispose { plugin.isControlActivityVisible = false }
    }

    LaunchedEffect(targetPlayer) {
        onTargetPlayerChanged(targetPlayer)
    }
    // The volume keys follow whichever volume is on screen
    LaunchedEffect(sheet) {
        onOutputsShownChange(sheet == PlayerSheet.Outputs)
    }
    LaunchedEffect(isReachable) {
        if (!isReachable) sheet = null
    }

    // The player object changes in place, so reading this is what brings the new values in
    val refreshKey = refreshState
    val emptyPlayer = remember { plugin.getEmptyPlayer() }
    val hasPlayer = targetPlayer != null
    val displayPlayer = targetPlayer ?: emptyPlayer
    val playing = displayPlayer.isPlaying
    val title = displayPlayer.title
    val artist = displayPlayer.artist
    val length = displayPlayer.length
    val seekAllowed = displayPlayer.isSeekAllowed

    LaunchedEffect(targetPlayer, refreshKey) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                positionMs = targetPlayer?.position?.coerceAtLeast(0) ?: 0
                delay(if (targetPlayer?.isPlaying == true) 200 else 1000)
            }
        }
    }
    val position: () -> Long = remember {
        { if (draggingPosition) sliderPosition.toLong() else positionMs }
    }

    val albumArt = remember(refreshKey, targetPlayerName) {
        runCatching { targetPlayer?.getAlbumArt() }.getOrNull()
    }
    // Starting with the color found before the player opened avoids changing color once it is here
    var coverColor by remember { mutableStateOf(CoverSeeds.peek(displayPlayer.albumArtUrl)) }
    val artUrl = displayPlayer.albumArtUrl
    LaunchedEffect(albumArt, artUrl) {
        if (albumArt != null) {
            coverColor = CoverSeeds.find(artUrl, albumArt)
        } else if (artUrl.isEmpty()) {
            // While the next cover is still on its way the last color stays
            coverColor = null
        }
    }

    val preferencesVersion = rememberPreferencesVersion(plugin.preferences)
    val intervalTime = remember(preferencesVersion) {
        (plugin.preferences.getString(
            context.getString(R.string.mpris_time_key),
            context.getString(R.string.mpris_time_default)
        ) ?: context.getString(R.string.mpris_time_default)).toIntOrNull() ?: 10000000
    }

    // Videos get their own screen. The computer doesn't say what it plays, so it is guessed
    val url = displayPlayer.url
    val album = displayPlayer.album
    val guess = looksLikeVideo(
        targetPlayerName, title, album, url,
        coverAspect = albumArt?.let { it.width.toFloat() / it.height },
    )
    var guessedVideo by rememberSaveable { mutableStateOf(guess) }
    var guessedFor by rememberSaveable { mutableStateOf(targetPlayerName) }
    val artPending = albumArt == null && artUrl.isNotEmpty()
    LaunchedEffect(targetPlayerName, guess, artPending, title.isEmpty()) {
        // Between two videos, and after the last one, there is no title: the screen stays as it was
        if (title.isEmpty() && guessedFor == targetPlayerName) return@LaunchedEffect
        // Players report new media in several messages and its picture later: let them settle
        if (guessedFor == targetPlayerName) delay(if (artPending) 2000 else 400)
        guessedFor = targetPlayerName
        guessedVideo = guess
    }
    val choiceKey = plugin.device.deviceId + "/" + targetPlayerName
    // What the user once said is a film or series is a video, whatever the player reports
    val picked = remember(choiceKey, title, CatalogStore.version) {
        catalogAvailable && title.isNotEmpty() && CatalogStore.pick(context, pickKey(choiceKey, title)) != null
    }
    val videoMode = hasPlayer && (VideoModeChoices.byPlayer[choiceKey] ?: (picked || guessedVideo))
    var cinemaAsked by rememberSaveable { mutableStateOf(false) }
    val cinema = cinemaAsked && videoMode && isReachable

    // Films and series: their titles are only looked up once the user has allowed it
    val catalog = rememberCatalogState(choiceKey, title, url, active = videoMode)
    val catalogInfo = (catalog as? CatalogState.Found)?.info
    val catalogKey = pickKey(choiceKey, title)
    // Saying what is playing is about the title there was when it was asked
    var identifying by remember { mutableStateOf<Identifying?>(null) }
    var recommended by remember { mutableStateOf<Pair<Film, String>?>(null) }
    // The theme grows from the poster when there is one, as the computer's picture may be a logo
    val catalogPicture = pictureUrl(
        when (catalogInfo) {
            is MediaInfo.Series -> catalogInfo.show.image
            is MediaInfo.Movie -> catalogInfo.film.backdrop ?: catalogInfo.film.image
            null -> null
        },
        342,
    )
    val catalogBitmap = rememberPicture(catalogPicture)
    var catalogColor by remember { mutableStateOf<Color?>(null) }
    LaunchedEffect(catalogBitmap) {
        catalogColor = catalogBitmap?.let { CoverSeeds.find(catalogPicture.orEmpty(), it) }
    }

    // Lyrics: nothing leaves the device until the user has turned them on
    val appPreferences = remember(context) { DefaultPreferences.get(context) }
    val lyricsEnabled = rememberBooleanPreference(appPreferences, LyricsConsent.KEY, false)
    var lyricsRetry by remember { mutableIntStateOf(0) }
    var lookup by remember { mutableStateOf<Pair<SongKey, Lyrics>?>(null) }
    val song = SongKey(title, artist, displayPlayer.album, if (length > 0) (length + 500) / 1000 else 0)
    LaunchedEffect(lyricsEnabled, song, lyricsRetry, videoMode) {
        if (!lyricsEnabled || song.title.isEmpty() || videoMode) return@LaunchedEffect
        // Players report a new song in several messages; wait for it to settle
        delay(600)
        lookup = song to lyricsRepository.lyrics(song)
    }
    val lyricsState = when {
        !lyricsEnabled -> LyricsUiState.Off
        song.title.isEmpty() -> LyricsUiState.NothingPlaying
        else -> lookup?.takeIf { it.first == song }?.let { LyricsUiState.Loaded(it.second) }
            ?: LyricsUiState.Loading
    }

    var volumeValue by remember(targetPlayerName) {
        mutableFloatStateOf(displayPlayer.volume.coerceAtLeast(0).toFloat())
    }
    LaunchedEffect(refreshKey, displayPlayer.volume) {
        volumeValue = displayPlayer.volume.coerceAtLeast(0).toFloat()
    }

    val openness = remember { Animatable(if (lyricsOpen) 1f else 0f) }
    LaunchedEffect(lyricsOpen) {
        openness.animateTo(if (lyricsOpen) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = 300f))
    }

    CoverTheme(seed = catalogColor ?: coverColor ?: MaterialTheme.colorScheme.primary, black = cinema) {
        val colors = MaterialTheme.colorScheme
        val barButtonColors = IconButtonDefaults.filledIconButtonColors(
            containerColor = colors.surfaceContainer,
            contentColor = colors.onSurface,
        )
        BoxWithConstraints(
            Modifier
                .sharedPlayerBounds(transitionId?.let(::playerContainerKey), RoundedCornerShape(32.dp))
                .fillMaxSize()
        ) {
        val sideSheets = maxWidth >= SIDE_SHEET_MIN_WIDTH_DP.dp

        val videoSource = cleanTitle(title).let { clean ->
            if (clean.isFile) {
                listOfNotNull(clean.year, stringResource(R.string.mpris_file_in, targetPlayerName))
            } else {
                listOfNotNull(artist.ifEmpty { null }, siteName(url) ?: targetPlayerName)
            }.joinToString(" · ")
        }
        val stepSeconds = intervalTime / 1_000_000
        val videoUi = VideoUi(
            title = cleanTitle(title),
            source = videoSource,
            art = albumArt,
            playing = playing,
            length = length,
            seekable = seekAllowed,
            rate = displayPlayer.playbackRate.takeIf { it > 0 } ?: 1.0,
            volume = volumeValue.takeIf { hasPlayer && displayPlayer.isSetVolumeAllowed },
            stepSeconds = stepSeconds,
            previousEnabled = displayPlayer.isGoPreviousAllowed,
            playEnabled = if (playing) displayPlayer.isPauseAllowed else displayPlayer.isPlayAllowed,
            nextEnabled = displayPlayer.isGoNextAllowed,
            subtitlesOn = VideoKeyMarks.subtitles[choiceKey] == true,
            fullscreenOn = VideoKeyMarks.fullscreen[choiceKey] == true,
        )
        fun flip(marks: MutableMap<String, Boolean>) {
            marks[choiceKey] = marks[choiceKey] != true
        }
        // Subtitles and full screen are typed on the computer, which needs its remote input
        val keyboard = plugin.device.getPlugin<MousePadPlugin>()?.takeIf { it.isKeyboardEnabled }
        val videoActions = VideoActions(
            onPlayPause = { targetPlayer?.sendPlayPause() },
            onStep = { forward ->
                targetPlayer?.sendSeek(if (forward) intervalTime else -intervalTime)
                val step = (if (forward) intervalTime else -intervalTime) / 1000
                positionMs = (positionMs + step).coerceIn(0, length.coerceAtLeast(0))
            },
            onSeekTo = { moment ->
                targetPlayer?.sendSetPosition(moment.toInt())
                positionMs = moment
            },
            onPrevious = { targetPlayer?.sendPrevious() },
            onNext = { targetPlayer?.sendNext() },
            onVolume = { value ->
                volumeValue = value
                targetPlayer?.sendSetVolume(value.roundToInt())
            },
            onOpenOutputs = if (volumePlugin == null) null else ({ sheet = PlayerSheet.Outputs }),
            onSubtitles = keyboard?.let { plugin ->
                {
                    plugin.sendText(subtitleKey(targetPlayerName))
                    flip(VideoKeyMarks.subtitles)
                }
            },
            onFullscreen = keyboard?.let { plugin ->
                {
                    plugin.sendText("f")
                    flip(VideoKeyMarks.fullscreen)
                }
            },
            onFixSubtitles = { flip(VideoKeyMarks.subtitles) },
            onFixFullscreen = { flip(VideoKeyMarks.fullscreen) },
            onContinueHere = targetPlayer?.takeIf { !it.getHttpUrl().isNullOrEmpty() }
                ?.let { target -> { openPlayerUrl(context, target) } },
            onCinema = { cinemaAsked = true },
        )

        // With two columns of music the picker sits over the left one
        val pickerShift by animateFloatAsState(
            if (videoMode) 0f else chipShift,
            MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "pickerShift",
        )
        val playerPicker: @Composable () -> Unit = {
            if (playerList.isNotEmpty()) {
                Box(Modifier.offset { IntOffset(pickerShift.dp.roundToPx(), 0) }) {
                    PlayerSplitButton(
                        name = targetPlayerName.ifEmpty { playerList.first() },
                        menuOpen = showPlayerMenu,
                        onNext = {
                            // With nothing else to jump to, the list is shown instead
                            if (playerList.size > 1) {
                                selectPlayer(playerList[(playerList.indexOf(targetPlayerName) + 1) % playerList.size])
                            } else {
                                showPlayerMenu = true
                            }
                        },
                        onMenuChange = { showPlayerMenu = it },
                    )
                    KdeDropdownMenu(
                        expanded = showPlayerMenu,
                        onDismissRequest = { showPlayerMenu = false },
                        items = playerList.map { name ->
                            KdeMenuItem(name, selected = name == targetPlayerName) {
                                selectPlayer(name)
                                showPlayerMenu = false
                            }
                        },
                    )
                }
            }
        }
        val backButton: @Composable () -> Unit = {
            FilledIconButton(
                onClick = onBack,
                colors = barButtonColors,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(48.dp),
            ) {
                Icon(AppIcons.ArrowBack, stringResource(R.string.navigate_up))
            }
        }
        val barActions: @Composable RowScope.() -> Unit = {
            val target = targetPlayer
            ConnectedIconButtons(
                actions = listOfNotNull(
                    // Only players that report a web address can be continued on this device
                    if (!videoMode && target != null && !target.getHttpUrl().isNullOrEmpty()) {
                        ConnectedAction(AppIcons.Phonelink, stringResource(R.string.mpris_open_url)) {
                            openPlayerUrl(context, target)
                        }
                    } else {
                        null
                    },
                    // The guess can be wrong, so the mode can always be changed by hand
                    if (hasPlayer && (videoMode || !isMusicApp(targetPlayerName))) {
                        ConnectedAction(
                            if (videoMode) AppIcons.MusicNote else AppIcons.Movie,
                            stringResource(if (videoMode) R.string.mpris_music_mode else R.string.mpris_video_mode),
                        ) { VideoModeChoices.byPlayer[choiceKey] = !videoMode }
                    } else {
                        null
                    },
                    ConnectedAction(AppIcons.Settings, stringResource(R.string.settings)) {
                        sheet = PlayerSheet.Settings
                    },
                ),
                buttonSize = DpSize(52.dp, 48.dp),
                modifier = Modifier.padding(end = 12.dp),
            )
        }
        val barColors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.surface,
            scrolledContainerColor = colors.surface,
        )

        val videoScroll = rememberScrollState()
        val videoSideScroll = rememberScrollState()

        if (cinema) {
            CinemaScreen(
                ui = videoUi,
                actions = videoActions,
                position = position,
                onExit = { cinemaAsked = false },
                pictureModifier = Modifier.sharedPlayerBounds(
                    transitionId?.let(::playerCoverKey), RoundedCornerShape(32.dp)
                ),
            )
        } else if (identifying != null) {
            identifying?.let { asked ->
                PickScreen(
                    start = asked.start,
                    site = asked.site,
                    onDismiss = { identifying = null },
                    onPick = { pick ->
                        CatalogStore.remember(context, asked.key, pick)
                        identifying = null
                    },
                )
            }
        } else Scaffold(
            // While a side sheet covers it, screen readers shouldn't wander behind
            modifier = if (sideSheets && sheet != null) Modifier.clearAndSetSemantics {} else Modifier,
            containerColor = colors.surface,
            topBar = {
                // The video's glow goes on behind the bar, which only gets a fade of its own while
                // something is scrolled under it
                CenterAlignedTopAppBar(
                    title = playerPicker,
                    navigationIcon = backButton,
                    actions = barActions,
                    colors = if (videoMode) {
                        TopAppBarDefaults.topAppBarColors(containerColor = colors.surface.copy(alpha = 0f))
                    } else {
                        barColors
                    },
                    modifier = if (!videoMode) Modifier else Modifier.drawBehind {
                        // A series has its name right under the bar, which has to cover it at once
                        val text = catalogInfo is MediaInfo.Series
                        val scrolled = maxOf(videoScroll.value, videoSideScroll.value) / (if (text) 8 else 32).dp.toPx()
                        if (scrolled > 0f) {
                            drawRect(
                                Brush.verticalGradient(
                                    0f to colors.surface,
                                    (if (text) 0.85f else 0.6f) to colors.surface.copy(alpha = if (text) 1f else 0.85f),
                                    1f to Color.Transparent,
                                ),
                                alpha = scrolled.coerceAtMost(1f),
                            )
                        }
                    },
                )
            }
        ) { padding ->
            // Changing mode, the cover turns into the video's picture or back, and the rest fades across
            SharedTransitionLayout(Modifier.fillMaxSize()) {
                val morph = MaterialTheme.motionScheme.defaultSpatialSpec<Rect>()
                val slide = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                val appear = MaterialTheme.motionScheme.slowEffectsSpec<Float>()
                val vanish = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                AnimatedContent(
                    targetState = videoMode,
                    transitionSpec = {
                        (fadeIn(appear) + slideInVertically(slide) { it / 16 }) togetherWith fadeOut(vanish)
                    },
                    label = "playerMode",
                ) { video ->
                    val modeCover = Modifier.sharedBounds(
                        sharedContentState = rememberSharedContentState("mode-cover"),
                        animatedVisibilityScope = this,
                        boundsTransform = BoundsTransform { _, _ -> morph },
                        resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Crop),
                        clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(32.dp)),
                    )
                    if (video) {
                        val direction = LocalLayoutDirection.current
                        Box(
                            Modifier
                                .fillMaxSize()
                                .padding(
                                    start = padding.calculateStartPadding(direction),
                                    end = padding.calculateEndPadding(direction),
                                    bottom = padding.calculateBottomPadding(),
                                )
                        ) {
                            VideoScreen(
                                topInset = padding.calculateTopPadding(),
                                scroll = videoScroll,
                                sideScroll = videoSideScroll,
                                ui = videoUi,
                                actions = videoActions,
                                position = position,
                                catalog = catalog,
                                catalogActions = CatalogActions(
                                    onEnable = { CatalogStore.allow(context, true) },
                                    onNotNow = { CatalogStore.allow(context, false) },
                                    onIdentify = {
                                        identifying = Identifying(
                                            key = catalogKey,
                                            start = pickStart(guessMedia(title, url), catalogInfo),
                                            site = (catalog as? CatalogState.Identify)?.site,
                                        )
                                    },
                                    onEpisode = { number ->
                                        (catalogInfo as? MediaInfo.Series)?.let {
                                            CatalogStore.remember(context, catalogKey, Pick(true, it.show.id, it.season, number))
                                        }
                                    },
                                    onOpenFilm = { film ->
                                        recommended = film to (catalogInfo as? MediaInfo.Movie)?.film?.name.orEmpty()
                                        sheet = PlayerSheet.Recommended
                                    },
                                ),
                                pictureModifier = Modifier
                                    .sharedPlayerBounds(transitionId?.let(::playerCoverKey), RoundedCornerShape(32.dp))
                                    .then(modeCover),
                            )
                            DeviceDisconnectedOverlay(isReachable = isReachable)
                        }
                    } else BoxWithConstraints(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        val wide = isWidePlayer(maxWidth.value, maxHeight.value)
                        val fontScale = LocalDensity.current.fontScale
                        val closed = if (wide) {
                            wideFrames(maxWidth.value, maxHeight.value, fontScale)
                        } else {
                            phoneFrames(maxWidth.value, maxHeight.value, fontScale, openLyrics = false)
                        }
                        val opened = if (wide) closed else phoneFrames(maxWidth.value, maxHeight.value, fontScale, openLyrics = true)

                        val shift = if (wide) closed.cover.x + closed.cover.width / 2 - maxWidth.value / 2 else 0f
                        SideEffect { chipShift = shift }

                        val scrollState = rememberScrollState()
                        LaunchedEffect(lyricsOpen) {
                            if (lyricsOpen) scrollState.animateScrollTo(0)
                        }
                        BackHandler(enabled = lyricsOpen && !wide) { lyricsOpen = false }

                        val look = remember(title, artist) { coverLookFor(title, artist) }
                        val shapeKey = playing to look

                        PlayerLayout(
                            closed = closed,
                            opened = opened,
                            openness = { if (wide) 0f else openness.value },
                            modifier = Modifier.verticalScroll(scrollState, enabled = wide || !lyricsOpen),
                            halo = {
                                val shape = rememberMorphingShape(shapeKey) {
                                    if (playing) flowerOutline(look.lobes, look.depth * 1.6f) else squircleOutline()
                                }
                                val alpha by animateFloatAsState(if (playing) 0.75f else 0f, label = "halo")
                                val rotation = remember { Animatable(0f) }
                                LaunchedEffect(playing) {
                                    if (playing) {
                                        rotation.animateTo(
                                            rotation.value + 360f,
                                            infiniteRepeatable(tween(28_000, easing = LinearEasing)),
                                        )
                                    }
                                }
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            this.shape = shape()
                                            clip = true
                                            rotationZ = rotation.value
                                            this.alpha = alpha
                                        }
                                        .background(colors.primaryContainer)
                                )
                            },
                            cover = {
                                val shape = rememberMorphingShape(shapeKey) {
                                    if (playing) flowerOutline(look.lobes, look.depth) else squircleOutline()
                                }
                                val scale by animateFloatAsState(
                                    if (playing || lyricsOpen) 1f else 0.9f,
                                    spring(dampingRatio = 0.6f, stiffness = 200f),
                                    label = "coverScale",
                                )
                                Box(
                                    Modifier
                                        .sharedPlayerBounds(transitionId?.let(::playerCoverKey), RoundedCornerShape(32.dp))
                                        .then(modeCover)
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            this.shape = shape()
                                            clip = true
                                            scaleX = scale
                                            scaleY = scale
                                        }
                                ) {
                                    Cover(albumArt)
                                }
                            },
                            title = {
                                val open = openness.value.coerceIn(0f, 1f).takeUnless { wide } ?: 0f
                                val alignment = BiasAlignment.Horizontal(-open)
                                val shareable = hasPlayer && title.isNotEmpty()
                                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                                    // Balances the share button while the title is centered
                                    if (shareable) Spacer(Modifier.width(48.dp * (1 - open)))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            text = if (hasPlayer) title else stringResource(R.string.no_players_connected),
                                            fontSize = lerp(28.sp, 21.sp, open),
                                            lineHeight = lerp(34.sp, 26.sp, open),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.align(alignment),
                                        )
                                        Text(
                                            text = artist,
                                            fontSize = 15.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.align(alignment),
                                        )
                                    }
                                    if (shareable) {
                                        IconButton(onClick = {
                                            shareText(context, songShareText(title, artist, targetPlayer?.getHttpUrl()))
                                        }) {
                                            Icon(
                                                AppIcons.Share,
                                                stringResource(R.string.mpris_share_song),
                                                tint = colors.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            },
                            progress = {
                                if (seekAllowed) {
                                    Column(Modifier.fillMaxSize()) {
                                        WavySeekBar(
                                            position = position,
                                            length = length,
                                            playing = playing,
                                            onSeeking = {
                                                draggingPosition = true
                                                sliderPosition = it
                                            },
                                            onSeekFinished = {
                                                targetPlayer?.sendSetPosition(sliderPosition.roundToInt())
                                                positionMs = sliderPosition.toLong()
                                                draggingPosition = false
                                            },
                                            modifier = Modifier.height(32.dp),
                                        )
                                        PlaybackTimes(
                                            position = position,
                                            length = length,
                                            showRemaining = showRemainingTime,
                                            onToggle = { showRemainingTime = !showRemainingTime },
                                        )
                                    }
                                }
                            },
                            transport = {
                                TransportGroup(
                                    playing = playing,
                                    showSkips = displayPlayer.isGoPreviousAllowed || displayPlayer.isGoNextAllowed,
                                    previousEnabled = hasPlayer && displayPlayer.isGoPreviousAllowed,
                                    playEnabled = hasPlayer &&
                                        if (playing) displayPlayer.isPauseAllowed else displayPlayer.isPlayAllowed,
                                    nextEnabled = hasPlayer && displayPlayer.isGoNextAllowed,
                                    onPrevious = { targetPlayer?.sendPrevious() },
                                    onPlayPause = { targetPlayer?.sendPlayPause() },
                                    onNext = { targetPlayer?.sendNext() },
                                )
                            },
                            secondary = {
                                // Only the actions the player supports
                                val actions = listOfNotNull(
                                    if (displayPlayer.isShuffleAllowed) {
                                        val shuffle = displayPlayer.shuffle
                                        PlayerAction(
                                            icon = if (shuffle) AppIcons.ShuffleOn else AppIcons.Shuffle,
                                            label = stringResource(R.string.mpris_shuffle),
                                            checked = shuffle,
                                        ) { targetPlayer?.sendSetShuffle(!shuffle) }
                                    } else {
                                        null
                                    },
                                    if (seekAllowed) {
                                        PlayerAction(AppIcons.FastRewind, stringResource(R.string.mpris_rew)) {
                                            targetPlayer?.sendSeek(intervalTime * -1)
                                        }
                                    } else {
                                        null
                                    },
                                    if (hasPlayer && displayPlayer.isStopAllowed) {
                                        PlayerAction(AppIcons.Stop, stringResource(R.string.mpris_stop)) {
                                            targetPlayer?.sendStop()
                                        }
                                    } else {
                                        null
                                    },
                                    if (seekAllowed) {
                                        PlayerAction(AppIcons.FastForward, stringResource(R.string.mpris_ff)) {
                                            targetPlayer?.sendSeek(intervalTime)
                                        }
                                    } else {
                                        null
                                    },
                                    if (displayPlayer.isLoopStatusAllowed) {
                                        val loop = displayPlayer.loopStatus
                                        PlayerAction(
                                            icon = when (loop) {
                                                "Track" -> AppIcons.RepeatOne
                                                "Playlist" -> AppIcons.RepeatOn
                                                else -> AppIcons.Repeat
                                            },
                                            label = stringResource(R.string.mpris_loop),
                                            checked = loop == "Track" || loop == "Playlist",
                                        ) {
                                            targetPlayer?.sendSetLoopStatus(
                                                when (loop) {
                                                    "None" -> "Track"
                                                    "Track" -> "Playlist"
                                                    else -> "None"
                                                }
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                                ActionRow(actions)
                            },
                            volume = {
                                VolumeRow(
                                    volume = volumeValue.takeIf { hasPlayer && displayPlayer.isSetVolumeAllowed },
                                    onVolumeChange = { value ->
                                        volumeValue = value
                                        targetPlayer?.sendSetVolume(value.roundToInt())
                                    },
                                    onOpenOutputs = if (volumePlugin == null) null else ({ sheet = PlayerSheet.Outputs }),
                                )
                            },
                            lyrics = {
                                // With two columns the panel is always open
                                val panelOpenness = { if (wide) 1f else openness.value.coerceIn(0f, 1f) }
                                val showPanel by remember(wide) { derivedStateOf { panelOpenness() > 0.5f } }
                                val shareLyrics: (() -> Unit)? = (lyricsState as? LyricsUiState.Loaded)
                                    ?.let { lyricsShareText(title, artist, it.lyrics) }
                                    ?.let { text -> { shareText(context, text) } }
                                Box(Modifier.fillMaxSize()) {
                                    Box(
                                        Modifier
                                            .fillMaxSize()
                                            // While collapsed, the card leaves room above it for its tab
                                            .layout { measurable, constraints ->
                                                val top = (PEEK_TAB_HEIGHT * (1 - panelOpenness())).dp.roundToPx()
                                                val card = measurable.measure(constraints.offset(vertical = -top))
                                                layout(constraints.maxWidth, constraints.maxHeight) { card.place(0, top) }
                                            }
                                            .graphicsLayer {
                                                shape = RoundedCornerShape(lerp(28.dp, 36.dp, panelOpenness()))
                                                clip = true
                                            }
                                            .background(colors.surfaceContainerHigh)
                                    ) {
                                        if (showPanel) {
                                            Box(Modifier.graphicsLayer { alpha = 2 * panelOpenness() - 1 }) {
                                                LyricsPanel(
                                                    state = lyricsState,
                                                    position = position,
                                                    large = wide,
                                                    onEnable = { LyricsConsent.set(appPreferences, true) },
                                                    onRetry = {
                                                        lookup = null
                                                        lyricsRetry++
                                                    },
                                                    onSeek = if (seekAllowed) {
                                                        { time: Long ->
                                                            targetPlayer?.sendSetPosition(time.toInt())
                                                            positionMs = time
                                                        }
                                                    } else {
                                                        null
                                                    },
                                                    onClose = if (wide) null else ({ lyricsOpen = false }),
                                                    onShare = shareLyrics,
                                                )
                                            }
                                        } else {
                                            LyricsPeek(
                                                state = lyricsState,
                                                position = position,
                                                onClick = { lyricsOpen = true },
                                                modifier = Modifier.graphicsLayer { alpha = 1 - 2 * panelOpenness() },
                                            )
                                        }
                                    }
                                    if (!showPanel) {
                                        LyricsTab(
                                            onClick = { lyricsOpen = true },
                                            modifier = Modifier
                                                .align(Alignment.TopCenter)
                                                .graphicsLayer { alpha = 1 - 2 * panelOpenness() },
                                        )
                                    }
                                }
                            },
                        )
                        DeviceDisconnectedOverlay(isReachable = isReachable)
                    }
                }
            }
        }

        val sheetContent: @Composable (PlayerSheet) -> Unit = { shown ->
            when (shown) {
                PlayerSheet.Outputs -> volumePlugin?.let {
                    SystemVolumeScreen(plugin = it, modifier = Modifier.fillMaxWidth())
                }

                PlayerSheet.Settings -> MprisPluginSettingsScreen(plugin, Modifier.fillMaxWidth())

                PlayerSheet.Recommended -> recommended?.let { (film, because) ->
                    val computer = plugin.device.getPlugin<SharePlugin>()?.takeIf { isReachable }
                    val page = "https://www.themoviedb.org/movie/${film.id}"
                    FilmSheet(
                        film = film,
                        because = because,
                        onOpenOnComputer = computer?.let {
                            {
                                it.sendUrls(listOf(page))
                                sheet = null
                            }
                        },
                        onShare = { shareText(context, film.name + "\n" + page) },
                    )
                }
            }
        }
        val sheetTitle: @Composable (PlayerSheet) -> String = { shown ->
            when (shown) {
                PlayerSheet.Outputs -> stringResource(R.string.mpris_tab_volume)
                PlayerSheet.Settings -> plugin.displayName
                PlayerSheet.Recommended -> stringResource(R.string.mpris_catalog_recommended)
            }
        }
        if (sideSheets) {
            // Remembers what it showed, so that it can slide away with its content
            var last by remember { mutableStateOf(PlayerSheet.Settings) }
            val shown = sheet ?: last
            SideEffect { last = shown }
            PlayerSideSheet(
                visible = sheet != null,
                title = sheetTitle(shown),
                onDismiss = { sheet = null },
            ) { sheetContent(shown) }
        } else {
            sheet?.let { shown ->
                PlayerBottomSheet(
                    // A film's sheet starts with its own name
                    title = if (shown == PlayerSheet.Recommended) "" else sheetTitle(shown),
                    onDismiss = { sheet = null },
                    onVolumeKey = onVolumeKey,
                ) { sheetContent(shown) }
            }
        }
        }
    }
}

/** What can be opened over the player. */
private enum class PlayerSheet { Outputs, Settings, Recommended }

/** What was on when the user went to say what it is. */
private data class Identifying(val key: String, val start: PickStart, val site: String?)

/**
 * The chosen player, in the middle of the top bar: its name jumps to the next one, and the arrow
 * beside it lists them all.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayerSplitButton(name: String, menuOpen: Boolean, onNext: () -> Unit, onMenuChange: (Boolean) -> Unit) {
    val chooseLabel = stringResource(R.string.mpris_choose_player)
    val turn by animateFloatAsState(if (menuOpen) 180f else 0f, label = "chevron")
    SplitButtonLayout(
        leadingButton = {
            SplitButtonDefaults.TonalLeadingButton(onClick = onNext, modifier = Modifier.height(48.dp)) {
                Text(
                    text = name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
        trailingButton = {
            SplitButtonDefaults.TonalTrailingButton(
                checked = menuOpen,
                onCheckedChange = onMenuChange,
                modifier = Modifier
                    .height(48.dp)
                    .semantics { contentDescription = chooseLabel },
            ) {
                Icon(
                    AppIcons.ChevronDown,
                    null,
                    Modifier
                        .size(SplitButtonDefaults.TrailingIconSize)
                        .graphicsLayer { rotationZ = turn },
                )
            }
        },
    )
}

@Composable
private fun Cover(albumArt: Bitmap?) {
    Crossfade(albumArt, animationSpec = tween(500), label = "cover") { art ->
        if (art != null) {
            Image(
                bitmap = art.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = AppIcons.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(maxWidth * 0.4f),
                )
            }
        }
    }
}

/** Elapsed and total time. Tapping the total switches it to the time left. */
@Composable
private fun PlaybackTimes(position: () -> Long, length: Long, showRemaining: Boolean, onToggle: () -> Unit) {
    val elapsed = position().coerceIn(0, length.coerceAtLeast(0))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = durationToProgress(elapsed.milliseconds),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = if (showRemaining) {
                remainingToProgress((length - elapsed).milliseconds)
            } else {
                durationToProgress(length.milliseconds)
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable(onClick = onToggle),
        )
    }
}

fun openPlayerUrl(context: Context, targetPlayer: MprisPlayer) {
    try {
        val httpUrl = targetPlayer.getHttpUrl() ?: return
        val transformedUrl = httpUrl
            .let { VideoUrlsHelper.convertToAndFromYoutubeTvLinks(it) }
            .let { VideoUrlsHelper.formatUriWithSeek(it, targetPlayer.position) }
            .toUri()
        val browserIntent = Intent(Intent.ACTION_VIEW, transformedUrl)
        context.startActivity(browserIntent)
        targetPlayer.sendPause()
    } catch (e: Exception) {
        Log.e("MprisNowPlaying", "Failed to open URL", e)
        Toast.makeText(context, context.getString(R.string.cant_open_url), Toast.LENGTH_LONG).show()
    }
}
