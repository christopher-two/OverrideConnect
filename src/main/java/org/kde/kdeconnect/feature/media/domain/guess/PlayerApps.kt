/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

private val musicPlayers = listOf(
    "spotify", "rhythmbox", "amarok", "elisa", "lollypop", "audacious", "strawberry", "clementine",
    "quodlibet", "deadbeef", "cmus", "mpd", "music", "tidal", "cider", "youtube music", "ytmdesktop",
)

private val videoPlayers = listOf(
    "vlc", "mpv", "celluloid", "totem", "videos", "kodi", "smplayer", "haruna", "dragon", "clapper",
    "stremio", "plex", "jellyfin", "showtime",
)

/** The video players whose key for the subtitles isn't the one of the web sites. */
private val playersWithVKey = listOf("vlc", "mpv", "celluloid", "haruna", "smplayer")

internal fun isMusicApp(playerName: String): Boolean = playerName.namesAny(musicPlayers)

internal fun isVideoApp(playerName: String): Boolean = playerName.namesAny(videoPlayers)

/** The key that turns the subtitles on and off. */
internal fun subtitlesKeyOf(playerName: String): String = if (playerName.namesAny(playersWithVKey)) "v" else "c"

/** Whole words only, so that "videos" doesn't match inside another name. */
private fun String.namesAny(names: List<String>): Boolean {
    val words = lowercase()
    return names.any { Regex("(^|[^a-z])${Regex.escape(it)}($|[^a-z])").containsMatchIn(words) }
}
