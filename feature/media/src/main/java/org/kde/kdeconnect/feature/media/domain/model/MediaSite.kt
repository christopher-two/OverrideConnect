/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** A web site that plays music or videos. */
enum class MediaSite(
    val host: String,
    val siteName: String,
    val isVideo: Boolean,
    /** Where it plays. The rest of its pages don't count. */
    private val watchPath: String = "/",
    /** Whether what it plays are films and series. */
    val hasCatalog: Boolean = false,
) {
    // The music ones come first, as their hosts are more specific
    YouTubeMusic("music.youtube.com", "YouTube Music", isVideo = false),
    Spotify("open.spotify.com", "Spotify", isVideo = false),
    SoundCloud("soundcloud.com", "SoundCloud", isVideo = false),
    Bandcamp("bandcamp.com", "Bandcamp", isVideo = false),
    Deezer("deezer.com", "Deezer", isVideo = false),
    AppleMusic("music.apple.com", "Apple Music", isVideo = false),
    YouTube("youtube.com", "YouTube", isVideo = true),
    YouTubeShort("youtu.be", "YouTube", isVideo = true),
    Netflix("netflix.com", "Netflix", isVideo = true, watchPath = "/watch", hasCatalog = true),
    PrimeVideo("primevideo.com", "Prime Video", isVideo = true, hasCatalog = true),
    DisneyPlus("disneyplus.com", "Disney+", isVideo = true, hasCatalog = true),
    Max("max.com", "Max", isVideo = true, hasCatalog = true),
    AppleTv("tv.apple.com", "Apple TV", isVideo = true, hasCatalog = true),
    Twitch("twitch.tv", "Twitch", isVideo = true),
    Vimeo("vimeo.com", "Vimeo", isVideo = true),
    Crunchyroll("crunchyroll.com", "Crunchyroll", isVideo = true, hasCatalog = true),
    Dailymotion("dailymotion.com", "Dailymotion", isVideo = true),
    ;

    private fun matches(host: String, path: String): Boolean =
        (host == this.host || host.endsWith("." + this.host)) && path.startsWith(watchPath)

    companion object {
        fun of(url: String): MediaSite? {
            if (!url.startsWith("http://") && !url.startsWith("https://")) return null
            val address = url.substringAfter("://")
            val host = address.substringBefore('/').substringBefore('?').substringBefore(':').lowercase()
            val path = "/" + address.substringAfter('/', "")
            return entries.find { it.matches(host, path) }
        }
    }
}
