/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.mapper

import org.kde.kdeconnect.core.picture.BitmapPicture
import org.kde.kdeconnect.feature.media.domain.model.LoopMode
import org.kde.kdeconnect.feature.media.domain.model.PlaybackPosition
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.plugins.mpris.MprisPlayer

internal fun MprisPlayer.toPlayer(): Player = Player(
    name = playerName,
    title = title,
    artist = artist,
    album = album,
    url = url,
    // If it isn't here yet, this asks for it, and the player says when it arrives
    cover = runCatching { getAlbumArt() }.getOrNull()?.let(::BitmapPicture),
    coverUrl = albumArtUrl,
    isPlaying = isPlaying,
    position = PlaybackPosition(
        reportedMs = lastPosition,
        reportedAtMs = lastPositionTime,
        rate = playbackRate,
        isPlaying = isPlaying,
    ),
    lengthMs = length,
    canSeek = isSeekAllowed,
    canPlayPause = if (isPlaying) isPauseAllowed else isPlayAllowed,
    canStop = isStopAllowed,
    canGoNext = isGoNextAllowed,
    canGoPrevious = isGoPreviousAllowed,
    volume = volume.takeIf { isSetVolumeAllowed },
    isShuffling = shuffle.takeIf { isShuffleAllowed },
    loopMode = if (isLoopStatusAllowed) loopModeOf(loopStatus) else null,
)

private fun loopModeOf(status: String): LoopMode = when (status) {
    "Track" -> LoopMode.Track
    "Playlist" -> LoopMode.Playlist
    else -> LoopMode.Off
}

internal fun LoopMode.toLoopStatus(): String = when (this) {
    LoopMode.Off -> "None"
    LoopMode.Track -> "Track"
    LoopMode.Playlist -> "Playlist"
}
