/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import android.graphics.Bitmap
import android.os.Build
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.PlaybackStateCompat

/** What the media session tells the system about the song. */
internal fun MprisPlayer.toMediaMetadata(cover: Bitmap?): MediaMetadataCompat = MediaMetadataCompat.Builder()
    .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
    .apply {
        if (artist.isNotEmpty()) {
            putString(MediaMetadataCompat.METADATA_KEY_AUTHOR, artist)
            putString(MediaMetadataCompat.METADATA_KEY_ARTIST, artist)
        }
        if (album.isNotEmpty()) putString(MediaMetadataCompat.METADATA_KEY_ALBUM, album)
        if (length > 0) putLong(MediaMetadataCompat.METADATA_KEY_DURATION, length)
        if (cover != null) putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, cover)
    }
    .build()

internal fun MprisPlayer.toPlaybackState(): PlaybackStateCompat {
    var actions = 0L
    if (isGoPreviousAllowed) actions = actions or PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS
    if (isPlaying && isPauseAllowed) actions = actions or PlaybackStateCompat.ACTION_PAUSE
    if (!isPlaying && isPlayAllowed) actions = actions or PlaybackStateCompat.ACTION_PLAY
    if (isGoNextAllowed) actions = actions or PlaybackStateCompat.ACTION_SKIP_TO_NEXT
    // Documentation says that this was added in Lollipop (21) but it seems to cause crashes on < Pie (28)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && isSeekAllowed) {
        actions = actions or PlaybackStateCompat.ACTION_SEEK_TO
    }
    return PlaybackStateCompat.Builder()
        .setActions(actions)
        .setState(
            if (isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED,
            position,
            if (isPlaying) 1f else 0f,
        )
        .build()
}
