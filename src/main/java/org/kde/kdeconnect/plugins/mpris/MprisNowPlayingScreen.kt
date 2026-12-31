/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import org.kde.kdeconnect.ui.compose.KdeMenuItem
import org.kde.kdeconnect.ui.compose.KdeDropdownMenu
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import org.kde.kdeconnect.helpers.VideoUrlsHelper
import org.kde.kdeconnect.plugins.mpris.MprisPlugin.MprisPlayer
import org.kde.kdeconnect.ui.compose.KdeShapeBadge
import org.kde.kdeconnect.ui.compose.KdeThickSlider
import org.kde.kdeconnect.ui.compose.preferences.rememberPreferencesVersion
import org.kde.kdeconnect_tp.R
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import org.kde.kdeconnect.ui.compose.icons.AppIcons

private fun remainingToProgress(remaining: Duration): String = "-" + durationToProgress(remaining)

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

private val AlbumArtSize = 232.dp
private val TransportSideSize = 72.dp
private val TransportCenterHeight = 96.dp
private val SecondaryControlHeight = 52.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MprisNowPlayingScreen(
    plugin: MprisPlugin,
    initialPlayerName: String,
    onTargetPlayerChanged: (MprisPlayer?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var refreshState by remember { mutableIntStateOf(0) }
    var playerList by remember { mutableStateOf(plugin.playerList) }
    var targetPlayerName by rememberSaveable { mutableStateOf(initialPlayerName) }
    var targetPlayer by remember { mutableStateOf(plugin.getPlayerStatus(initialPlayerName)) }
    var showRemainingTime by rememberSaveable { mutableStateOf(false) }
    var showPlayerMenu by remember { mutableStateOf(false) }
    var draggingPosition by remember { mutableStateOf(false) }
    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var positionTick by remember { mutableLongStateOf(0L) }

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
        onDispose {
            plugin.removePlayerListUpdatedHandler("activity")
            plugin.removePlayerStatusUpdatedHandler("activity")
            mainHandler.removeCallbacksAndMessages(null)
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        plugin.isControlActivityVisible = true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        plugin.isControlActivityVisible = false
    }

    LaunchedEffect(targetPlayer) {
        onTargetPlayerChanged(targetPlayer)
    }

    // Tick once per second to keep the position display up to date.
    LaunchedEffect(targetPlayerName, refreshState) {
        while (isActive) {
            delay(1000)
            positionTick++
        }
    }

    val refreshKey = refreshState
    val tick = positionTick
    val emptyPlayer = remember(refreshKey) { plugin.getEmptyPlayer() }
    val displayPlayer = targetPlayer ?: emptyPlayer

    val albumArt = remember(refreshKey, targetPlayerName) {
        runCatching { targetPlayer?.getAlbumArt() }.getOrNull()
    }

    val preferencesVersion = rememberPreferencesVersion(plugin.preferences)
    val intervalTime = remember(preferencesVersion) {
        (plugin.preferences.getString(
            context.getString(R.string.mpris_time_key),
            context.getString(R.string.mpris_time_default)
        ) ?: context.getString(R.string.mpris_time_default)).toIntOrNull() ?: 10000000
    }

    val length = displayPlayer.length
    val seekAllowed = displayPlayer.isSeekAllowed
    val currentPosition = if (draggingPosition) {
        sliderPosition.toLong()
    } else {
        // Reference tick so this is re-evaluated every second.
        val unusedTick = tick
        displayPlayer.position.coerceAtLeast(0)
    }

    // Surfaces for the secondary pill buttons (surfaceBright on the tinted page).
    val pillColors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceBright,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Artwork: the real cover when there is one, otherwise the two-shape placeholder from the design
        if (albumArt != null) {
            Image(
                bitmap = albumArt.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(AlbumArtSize)
                    .clip(RoundedCornerShape(36.dp)),
            )
        } else {
            KdeShapeBadge(
                size = AlbumArtSize,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialShapes.Cookie12Sided,
            ) {
                KdeShapeBadge(
                    size = AlbumArtSize / 2,
                    containerColor = MaterialTheme.colorScheme.primary,
                ) {
                    Icon(
                        imageVector = AppIcons.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(56.dp),
                    )
                }
            }
        }

        // Title
        Text(
            text = displayPlayer.title,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        // "Artist · player ▾": tapping it opens the player selector
        if (playerList.isEmpty()) {
            Text(
                text = stringResource(R.string.no_players_connected),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            val playerName = targetPlayerName.ifEmpty { playerList.first() }
            val artistLine = if (displayPlayer.artist.isNotEmpty()) {
                "${displayPlayer.artist} · $playerName"
            } else {
                playerName
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPlayerMenu = true }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = artistLine,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Icon(
                        imageVector = AppIcons.ArrowDropDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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

        // Seek bar: a library Slider (draggable) whose track is a wavy progress indicator
        if (seekAllowed) {
            val maxPosition = length.coerceAtLeast(1).toFloat()
            val sliderValue = if (draggingPosition) {
                sliderPosition
            } else {
                currentPosition.toFloat().coerceIn(0f, maxPosition)
            }
            val remaining = (length - currentPosition).coerceAtLeast(0)
            val seekState = remember(maxPosition) {
                SliderState(value = sliderValue, trackRange = 0f..maxPosition)
            }
            seekState.value = sliderValue

            Slider(
                state = seekState,
                onValueChange = {
                    draggingPosition = true
                    sliderPosition = it
                },
                onValueChangeFinished = {
                    targetPlayer?.sendSetPosition(sliderPosition.roundToInt())
                    draggingPosition = false
                },
                modifier = Modifier.fillMaxWidth(),
                track = { sliderState ->
                    LinearWavyProgressIndicator(
                        progress = { sliderState.coercedValueAsFraction },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp),
                    )
                },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = durationToProgress(currentPosition.milliseconds),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (showRemainingTime) {
                        remainingToProgress(remaining.milliseconds)
                    } else {
                        durationToProgress(length.milliseconds)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clickable { showRemainingTime = !showRemainingTime }
                        .padding(vertical = 12.dp),
                )
            }
        }

        // Transport row: small previous, wide play/pause, small next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (displayPlayer.isGoPreviousAllowed || displayPlayer.isGoNextAllowed) {
                FilledTonalIconButton(
                    onClick = { targetPlayer?.sendPrevious() },
                    enabled = displayPlayer.isGoPreviousAllowed,
                    modifier = Modifier.size(TransportSideSize),
                    shape = RoundedCornerShape(28.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.SkipPrevious,
                        contentDescription = stringResource(R.string.mpris_previous),
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            FilledIconButton(
                onClick = { targetPlayer?.sendPlayPause() },
                enabled = if (displayPlayer.isPlaying) displayPlayer.isPauseAllowed else displayPlayer.isPlayAllowed,
                modifier = Modifier
                    .weight(1f)
                    .height(TransportCenterHeight),
                shape = RoundedCornerShape(36.dp),
            ) {
                Icon(
                    imageVector = if (displayPlayer.isPlaying) AppIcons.Pause else AppIcons.PlayArrow,
                    contentDescription = stringResource(
                        if (displayPlayer.isPlaying) R.string.mpris_pause else R.string.mpris_play
                    ),
                    modifier = Modifier.size(40.dp),
                )
            }
            if (displayPlayer.isGoPreviousAllowed || displayPlayer.isGoNextAllowed) {
                FilledTonalIconButton(
                    onClick = { targetPlayer?.sendNext() },
                    enabled = displayPlayer.isGoNextAllowed,
                    modifier = Modifier.size(TransportSideSize),
                    shape = RoundedCornerShape(28.dp),
                ) {
                    Icon(
                        imageVector = AppIcons.SkipNext,
                        contentDescription = stringResource(R.string.mpris_next),
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }

        // Secondary actions: equal pills, only those the player supports
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (displayPlayer.isShuffleAllowed) {
                FilledTonalIconButton(
                    onClick = { targetPlayer?.sendSetShuffle(!displayPlayer.shuffle) },
                    modifier = Modifier
                        .weight(1f)
                        .height(SecondaryControlHeight),
                    shape = CircleShape,
                    colors = pillColors,
                ) {
                    Icon(
                        imageVector = if (displayPlayer.shuffle) AppIcons.ShuffleOn else AppIcons.Shuffle,
                        contentDescription = stringResource(R.string.mpris_shuffle),
                    )
                }
            }
            if (seekAllowed) {
                FilledTonalIconButton(
                    onClick = { targetPlayer?.sendSeek(intervalTime * -1) },
                    modifier = Modifier
                        .weight(1f)
                        .height(SecondaryControlHeight),
                    shape = CircleShape,
                    colors = pillColors,
                ) {
                    Icon(
                        imageVector = AppIcons.FastRewind,
                        contentDescription = stringResource(R.string.mpris_rew),
                    )
                }
            }
            if (displayPlayer.isStopAllowed) {
                FilledTonalIconButton(
                    onClick = { targetPlayer?.sendStop() },
                    modifier = Modifier
                        .weight(1f)
                        .height(SecondaryControlHeight),
                    shape = CircleShape,
                    colors = pillColors,
                ) {
                    Icon(
                        imageVector = AppIcons.Stop,
                        contentDescription = stringResource(R.string.mpris_stop),
                    )
                }
            }
            if (seekAllowed) {
                FilledTonalIconButton(
                    onClick = { targetPlayer?.sendSeek(intervalTime) },
                    modifier = Modifier
                        .weight(1f)
                        .height(SecondaryControlHeight),
                    shape = CircleShape,
                    colors = pillColors,
                ) {
                    Icon(
                        imageVector = AppIcons.FastForward,
                        contentDescription = stringResource(R.string.mpris_ff),
                    )
                }
            }
            if (displayPlayer.isLoopStatusAllowed) {
                val loopIcon = when (displayPlayer.loopStatus) {
                    "Track" -> AppIcons.RepeatOne
                    "Playlist" -> AppIcons.RepeatOn
                    else -> AppIcons.Repeat
                }
                FilledTonalIconButton(
                    onClick = {
                        val p = targetPlayer ?: return@FilledTonalIconButton
                        when (p.loopStatus) {
                            "None" -> p.sendSetLoopStatus("Track")
                            "Track" -> p.sendSetLoopStatus("Playlist")
                            "Playlist" -> p.sendSetLoopStatus("None")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(SecondaryControlHeight),
                    shape = CircleShape,
                    colors = pillColors,
                ) {
                    Icon(
                        imageVector = loopIcon,
                        contentDescription = stringResource(R.string.mpris_loop),
                    )
                }
            }
        }

        // Thick volume slider for the player
        if (displayPlayer.isSetVolumeAllowed) {
            var volumeValue by remember(targetPlayerName) {
                mutableFloatStateOf(displayPlayer.volume.coerceAtLeast(0).toFloat())
            }
            LaunchedEffect(refreshKey, displayPlayer.volume) {
                volumeValue = displayPlayer.volume.coerceAtLeast(0).toFloat()
            }
            KdeThickSlider(
                value = volumeValue,
                onValueChange = { value ->
                    volumeValue = value
                    targetPlayer?.sendSetVolume(value.roundToInt())
                },
                onValueChangeFinished = null,
                valueRange = 0f..100f,
                icon = AppIcons.VolumeUp,
                modifier = Modifier.semantics {
                    contentDescription = context.getString(R.string.mpris_volume)
                },
            )
        }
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
