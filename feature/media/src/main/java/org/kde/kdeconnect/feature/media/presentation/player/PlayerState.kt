/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player

import kotlin.math.roundToLong
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.Player
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.model.VideoMarks

data class PlayerState(
    val deviceId: String,
    /** Null until it's read. */
    val remote: MediaRemote? = null,
    /** The chosen player. It's kept while the device is away, and then there is no [player]. */
    val playerName: String = "",
    /** The other device doesn't say whether it's a video, so it's guessed. */
    val isGuessedVideo: Boolean = false,
    /** Whether the user said which film or series it is. */
    val isIdentified: Boolean = false,
    val marks: VideoMarks = VideoMarks(),
    /** The color that stands for the cover, as ARGB. */
    val coverColor: Int? = null,
    val isCinemaWanted: Boolean = false,
    val areLyricsOpen: Boolean = false,
    val sheet: PlayerSheet? = null,
) {
    val player: Player?
        get() = remote?.player(playerName)

    val playerNames: List<String>
        get() = remote?.players.orEmpty().map { it.name }

    val isReachable: Boolean
        get() = remote?.device?.isReachable != false

    val isVideo: Boolean
        get() = player != null && (marks.isVideo ?: (isIdentified || isGuessedVideo))

    /** Everything black but the video. */
    val isCinema: Boolean
        get() = isCinemaWanted && isVideo && isReachable

    val titleQuery: CatalogQuery?
        get() = player?.takeIf { it.title.isNotEmpty() }
            ?.let { CatalogQuery(deviceId, playerName, it.title, it.url) }

    /** What to look up about the video that is on, if there is one. */
    val catalogQuery: CatalogQuery?
        get() = titleQuery.takeIf { isVideo }

    /** What to look lyrics up for, if there is a song on. */
    val song: SongKey?
        get() = player?.takeIf { it.title.isNotEmpty() && !isVideo }?.let {
            val seconds = if (it.lengthMs > 0) (it.lengthMs / MS_PER_SECOND).roundToLong() else 0
            SongKey(it.title, it.artist, it.album, seconds)
        }

    private companion object {
        const val MS_PER_SECOND = 1_000.0
    }
}
