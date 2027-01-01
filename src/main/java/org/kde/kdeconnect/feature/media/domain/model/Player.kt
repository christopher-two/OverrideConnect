/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

import org.kde.kdeconnect.core.picture.Picture

/** An app of the other device that plays something. */
data class Player(
    val name: String,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    /** The address of what it plays. It can be a web page, a file or nothing. */
    val url: String = "",
    val cover: Picture? = null,
    /** The address of the cover, even while it's on its way. */
    val coverUrl: String = "",
    val isPlaying: Boolean = false,
    val position: PlaybackPosition = PlaybackPosition(0, 0),
    val lengthMs: Long = -1,
    val canSeek: Boolean = false,
    val canPlayPause: Boolean = true,
    val canStop: Boolean = true,
    val canGoNext: Boolean = true,
    val canGoPrevious: Boolean = true,
    /** From 0 to 100, or null if it can't be changed. */
    val volume: Int? = null,
    /** Null if it can't be changed. */
    val isShuffling: Boolean? = null,
    /** Null if it can't be changed. */
    val loopMode: LoopMode? = null,
) {
    /** Only what is in a web page can go on in the phone. */
    val webUrl: String?
        get() = url.takeIf { it.startsWith("http://") || it.startsWith("https://") }
}
