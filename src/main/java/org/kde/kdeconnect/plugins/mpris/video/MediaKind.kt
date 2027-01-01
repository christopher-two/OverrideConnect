/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

/*
 * The computer never says whether it is playing a video, so it has to be guessed from what a
 * player does report. No Android types here, so that the guesses can be unit tested.
 */

private val videoExtensions = setOf("mkv", "mp4", "m4v", "avi", "mov", "webm", "wmv", "flv", "mpg", "mpeg", "ts", "m2ts", "ogv", "3gp")
private val audioExtensions = setOf("mp3", "flac", "ogg", "oga", "opus", "m4a", "aac", "wav", "wma", "aiff", "ape", "mka")

private val musicPlayers = listOf(
    "spotify", "rhythmbox", "amarok", "elisa", "lollypop", "audacious", "strawberry", "clementine",
    "quodlibet", "deadbeef", "cmus", "mpd", "music", "tidal", "cider", "youtube music", "ytmdesktop",
)
private val videoPlayers = listOf(
    "vlc", "mpv", "celluloid", "totem", "videos", "kodi", "smplayer", "haruna", "dragon", "clapper",
    "stremio", "plex", "jellyfin", "showtime",
)

/** Sites by the end of their host name. [watchPath] narrows down those that are not all video. */
private class Site(val host: String, val name: String, val video: Boolean, val watchPath: String = "")

// The music ones come first, as their hosts are more specific
private val sites = listOf(
    Site("music.youtube.com", "YouTube Music", video = false),
    Site("open.spotify.com", "Spotify", video = false),
    Site("soundcloud.com", "SoundCloud", video = false),
    Site("bandcamp.com", "Bandcamp", video = false),
    Site("deezer.com", "Deezer", video = false),
    Site("music.apple.com", "Apple Music", video = false),
    Site("youtube.com", "YouTube", video = true),
    Site("youtu.be", "YouTube", video = true),
    Site("netflix.com", "Netflix", video = true, watchPath = "/watch"),
    Site("primevideo.com", "Prime Video", video = true),
    Site("disneyplus.com", "Disney+", video = true),
    Site("max.com", "Max", video = true),
    Site("tv.apple.com", "Apple TV", video = true),
    Site("twitch.tv", "Twitch", video = true),
    Site("vimeo.com", "Vimeo", video = true),
    Site("crunchyroll.com", "Crunchyroll", video = true),
    Site("dailymotion.com", "Dailymotion", video = true),
)

private fun siteOf(url: String): Site? {
    if (!url.startsWith("http://") && !url.startsWith("https://")) return null
    val address = url.substringAfter("://")
    val host = address.substringBefore('/').substringBefore('?').substringBefore(':').lowercase()
    val path = "/" + address.substringAfter('/', "")
    return sites.firstOrNull {
        (host == it.host || host.endsWith("." + it.host)) && path.startsWith(it.watchPath.ifEmpty { "/" })
    }
}

/** The name of the video or music site behind [url], if it is a known one. */
fun siteName(url: String): String? = siteOf(url)?.name

private fun extensionOf(text: String): String =
    text.substringBefore('?').substringBefore('#').substringAfterLast('/').substringAfterLast('.', "").lowercase()

private fun String.namesAny(names: List<String>): Boolean {
    val words = lowercase()
    // Whole words only, so that "videos" doesn't match inside another name
    return names.any { Regex("(^|[^a-z])${Regex.escape(it)}($|[^a-z])").containsMatchIn(words) }
}

/** Whether [player] is an app for listening, which never shows videos. */
fun isMusicApp(player: String): Boolean = player.namesAny(musicPlayers)

/**
 * Whether what [player] plays looks like a video. [coverAspect] is the width of its picture over
 * its height, or null when it sends none.
 */
fun looksLikeVideo(player: String, title: String, album: String, url: String, coverAspect: Float?): Boolean {
    if (player.namesAny(musicPlayers)) return false
    siteOf(url)?.let { return it.video }
    for (extension in listOf(extensionOf(url), extensionOf(title))) {
        if (extension in videoExtensions) return true
        if (extension in audioExtensions) return false
    }
    // Songs come tagged with their album, videos don't
    if (album.isNotBlank()) return false
    if (coverAspect != null) {
        if (coverAspect >= 1.5f) return true
        if (coverAspect <= 1.15f && !player.namesAny(videoPlayers)) return false
    }
    return player.namesAny(videoPlayers)
}

/** The keys that toggle subtitles differ from the video players to the web ones. */
fun subtitleKey(player: String): String =
    if (player.namesAny(listOf("vlc", "mpv", "celluloid", "haruna", "smplayer"))) "v" else "c"

/** A title fit to read. [year] and [quality] are only found in the names of files. */
data class MediaTitle(val name: String, val year: String? = null, val quality: String? = null, val isFile: Boolean = false)

private val releaseTags = Regex(
    "(?i)\\b(2160p|1440p|1080p|720p|480p|4k|uhd|hdr|blu-?ray|bdrip|brrip|web-?dl|web-?rip|hdtv|dvdrip|x26[45]|h ?26[45]|hevc|remux)\\b"
)
private val resolution = Regex("(?i)\\b(2160p|1440p|1080p|720p|480p|4k)\\b")
private val releaseYear = Regex("\\b(19|20)\\d{2}\\b")

/** Turns a file name such as `A.Film.2024.1080p.mkv` into its parts. Other titles stay as they are. */
fun cleanTitle(title: String): MediaTitle {
    val extension = extensionOf(title)
    if (extension !in videoExtensions && extension !in audioExtensions) return MediaTitle(title)

    var name = title.substringAfterLast('/').substringBeforeLast('.')
    // Dots and underscores stand for spaces only when there are no real ones
    name = name.replace('_', ' ')
    if (!name.trim().contains(' ')) name = name.replace('.', ' ')

    val quality = listOfNotNull(resolution.find(name)?.value?.lowercase(), extension.uppercase()).joinToString(" · ")
    releaseTags.find(name)?.let { if (it.range.first > 0) name = name.substring(0, it.range.first) }
    // The last year that isn't the start of the name: "2001 A Space Odyssey" is not from 2001
    val year = releaseYear.findAll(name).lastOrNull { it.range.first > 0 }
    if (year != null) name = name.substring(0, year.range.first)

    name = name.trim().trimEnd('-', '(', '[', ' ').trimStart(' ', '-')
    return MediaTitle(name.ifEmpty { title }, year?.value, quality, isFile = true)
}
