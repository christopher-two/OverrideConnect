/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import org.kde.kdeconnect.ui.compose.preferences.rememberPreferencesVersion
import org.kde.kdeconnect_tp.R
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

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
    val song = if (displayPlayer.artist.isEmpty()) {
        displayPlayer.title
    } else {
        "${displayPlayer.title} - ${displayPlayer.artist}"
    }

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (albumArt != null) {
            Image(
                bitmap = albumArt.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 280.dp)
                    .padding(8.dp),
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_album_art_placeholder),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 280.dp)
                    .padding(8.dp),
            )
        }

        if (playerList.isEmpty()) {
            Text(
                text = stringResource(R.string.no_players_connected),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        } else {
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPlayerMenu = true }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = targetPlayerName.ifEmpty { playerList.first() },
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_drop_down_24px),
                        contentDescription = null,
                    )
                }
                DropdownMenu(
                    expanded = showPlayerMenu,
                    onDismissRequest = { showPlayerMenu = false },
                ) {
                    playerList.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectPlayer(name)
                                showPlayerMenu = false
                            },
                        )
                    }
                }
            }
        }

        Text(
            text = song,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
        )

        // Playback mode controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (displayPlayer.isLoopStatusAllowed) {
                val loopIcon = when (displayPlayer.loopStatus) {
                    "Track" -> R.drawable.ic_loop_track_black
                    "Playlist" -> R.drawable.ic_loop_playlist_black
                    else -> R.drawable.ic_loop_none_black
                }
                IconButton(onClick = {
                    val p = targetPlayer ?: return@IconButton
                    when (p.loopStatus) {
                        "None" -> p.sendSetLoopStatus("Track")
                        "Track" -> p.sendSetLoopStatus("Playlist")
                        "Playlist" -> p.sendSetLoopStatus("None")
                    }
                }) {
                    Icon(
                        painter = painterResource(loopIcon),
                        contentDescription = stringResource(R.string.mpris_loop),
                    )
                }
            }
            IconButton(
                onClick = { targetPlayer?.sendPlayPause() },
                enabled = if (displayPlayer.isPlaying) displayPlayer.isPauseAllowed else displayPlayer.isPlayAllowed,
            ) {
                Icon(
                    painter = painterResource(
                        if (displayPlayer.isPlaying) R.drawable.ic_pause_black else R.drawable.ic_play_black
                    ),
                    contentDescription = stringResource(
                        if (displayPlayer.isPlaying) R.string.mpris_pause else R.string.mpris_play
                    ),
                )
            }
            if (displayPlayer.isShuffleAllowed) {
                IconButton(onClick = { targetPlayer?.sendSetShuffle(!displayPlayer.shuffle) }) {
                    Icon(
                        painter = painterResource(
                            if (displayPlayer.shuffle) R.drawable.ic_shuffle_on_black else R.drawable.ic_shuffle_off_black
                        ),
                        contentDescription = stringResource(R.string.mpris_shuffle),
                    )
                }
            }
        }

        // Transport controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (displayPlayer.isGoPreviousAllowed || displayPlayer.isGoNextAllowed) {
                IconButton(
                    onClick = { targetPlayer?.sendPrevious() },
                    enabled = displayPlayer.isGoPreviousAllowed,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_previous_black),
                        contentDescription = stringResource(R.string.mpris_previous),
                    )
                }
            }
            if (seekAllowed) {
                IconButton(
                    onClick = { targetPlayer?.sendSeek(intervalTime * -1) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_rewind_black),
                        contentDescription = stringResource(R.string.mpris_rew),
                    )
                }
            }
            if (displayPlayer.isStopAllowed) {
                IconButton(
                    onClick = { targetPlayer?.sendStop() },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_stop),
                        contentDescription = stringResource(R.string.mpris_stop),
                    )
                }
            }
            if (seekAllowed) {
                IconButton(
                    onClick = { targetPlayer?.sendSeek(intervalTime) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fast_forward_black),
                        contentDescription = stringResource(R.string.mpris_ff),
                    )
                }
            }
            if (displayPlayer.isGoPreviousAllowed || displayPlayer.isGoNextAllowed) {
                IconButton(
                    onClick = { targetPlayer?.sendNext() },
                    enabled = displayPlayer.isGoNextAllowed,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_next_black),
                        contentDescription = stringResource(R.string.mpris_next),
                    )
                }
            }
        }

        if (seekAllowed) {
            val maxPosition = length.coerceAtLeast(1).toFloat()
            val sliderValue = if (draggingPosition) {
                sliderPosition
            } else {
                currentPosition.toFloat().coerceIn(0f, maxPosition)
            }
            val remaining = (length - currentPosition).coerceAtLeast(0)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = durationToProgress(currentPosition.milliseconds),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Slider(
                    value = sliderValue,
                    onValueChange = {
                        draggingPosition = true
                        sliderPosition = it
                    },
                    onValueChangeFinished = {
                        targetPlayer?.sendSetPosition(sliderPosition.roundToInt())
                        draggingPosition = false
                    },
                    valueRange = 0f..maxPosition,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (showRemainingTime) {
                        remainingToProgress(remaining.milliseconds)
                    } else {
                        durationToProgress(length.milliseconds)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .clickable { showRemainingTime = !showRemainingTime }
                        .padding(start = 8.dp),
                )
            }
        }

        if (displayPlayer.isSetVolumeAllowed) {
            var volumeValue by remember(targetPlayerName) {
                mutableFloatStateOf(displayPlayer.volume.coerceAtLeast(0).toFloat())
            }
            LaunchedEffect(refreshKey, displayPlayer.volume) {
                volumeValue = displayPlayer.volume.coerceAtLeast(0).toFloat()
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_volume),
                    contentDescription = stringResource(R.string.mpris_volume),
                    modifier = Modifier
                        .width(30.dp)
                        .height(30.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = volumeValue,
                    onValueChange = { value ->
                        volumeValue = value
                        targetPlayer?.sendSetVolume(value.roundToInt())
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f),
                )
            }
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
