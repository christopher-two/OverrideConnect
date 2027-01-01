/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.catalog

import org.kde.kdeconnect.plugins.mpris.video.cleanTitle
import org.kde.kdeconnect.plugins.mpris.video.siteName

/*
 * Which film or series is playing has to be read from the title, as the computer says nothing else.
 * No Android types here, so that the guesses can be unit tested.
 */

/** What a title says about the film or series being watched. */
sealed interface MediaGuess {
    data class Episode(val show: String, val season: Int, val episode: Int) : MediaGuess

    /** A film, going by the name of its file. */
    data class Film(val name: String, val year: String?) : MediaGuess

    /** The title a streaming site gives, which may name a film or a series. */
    data class Title(val name: String) : MediaGuess

    /** A streaming site that only says its own name: the user has to say what it is. */
    data class Unnamed(val site: String) : MediaGuess

    /** Nothing to go by. It is not looked up unless the user says what it is. */
    data object Unsure : MediaGuess

    /** Neither a film nor a series. */
    data object Skip : MediaGuess
}

private val otherSites = setOf("YouTube", "YouTube Music", "Twitch", "Vimeo", "Dailymotion", "Spotify", "SoundCloud", "Bandcamp", "Deezer", "Apple Music")
private val streamingNames = listOf("Netflix", "Prime Video", "Disney+", "Max", "Apple TV", "Crunchyroll", "Paramount+")

private val videoFiles = Regex("(?i)\\.(mkv|mp4|m4v|avi|mov|webm|wmv|flv|mpg|mpeg|ts|m2ts|ogv)$")
private val releaseMarks = Regex("(?i)\\b(2160p|1440p|1080p|720p|480p|4k|uhd|blu-?ray|bdrip|brrip|web-?dl|web-?rip|hdtv|dvdrip|x26[45]|hevc|remux)\\b")

/** The ways a season and an episode are written, each with the two numbers as groups. */
private val episodeMarks = listOf(
    Regex("(?i)\\bS(\\d{1,2})[ ._:-]{0,2}E(\\d{1,3})\\b"),
    Regex("(?i)\\bT(\\d{1,2})[ ._:·-]{0,3}[EC](\\d{1,3})\\b"),
    Regex("(?i)\\b(\\d{1,2})x(\\d{2,3})\\b"),
    Regex("(?i)\\b(?:season|temporada)\\s?(\\d{1,2})\\W{1,4}(?:episode|episodio|capítulo|capitulo|ep\\.?)\\s?(\\d{1,3})\\b"),
)

/** The name before an episode mark, without what separates it. */
private fun showName(before: String): String {
    var name = before.substringAfterLast('/').replace('_', ' ')
    if (!name.trim().contains(' ')) name = name.replace('.', ' ')
    return name.trim()
        .trimEnd('-', '–', ':', '|', '·', '(', '[', ' ')
        // A year tells series apart in file names, but searching works better without it
        .replace(Regex("[ (]+(19|20)\\d{2}\\)?$"), "")
        .trim()
}

/** A streaming site's title without the name of the site around it. */
private fun withoutSite(title: String, site: String?): String {
    var name = title.trim()
    for (known in streamingNames + listOfNotNull(site)) {
        val quoted = Regex.escape(known)
        name = name.replace(Regex("(?i)\\s*[|\\-–·:]\\s*$quoted\\s*$"), "")
        name = name.replace(Regex("(?i)^\\s*$quoted\\s*[|\\-–·:]\\s*"), "")
    }
    return name.replace(Regex("(?i)^(watch|ver)\\s+"), "").trim()
}

fun guessMedia(title: String, url: String): MediaGuess {
    val site = siteName(url)
    if (site != null && site in otherSites) return MediaGuess.Skip
    if (title.isBlank()) return MediaGuess.Skip
    val streaming = site ?: streamingNames.firstOrNull { it.equals(title.trim(), ignoreCase = true) }
    val name = if (streaming != null) withoutSite(title, streaming) else title

    for (mark in episodeMarks) {
        val found = mark.find(name) ?: continue
        val show = showName(name.substring(0, found.range.first))
        if (show.isEmpty()) break
        return MediaGuess.Episode(show, found.groupValues[1].toInt(), found.groupValues[2].toInt())
    }

    if (videoFiles.containsMatchIn(title)) {
        val clean = cleanTitle(title)
        // Only names that look like a release: what the user filmed themselves stays private
        val release = clean.year != null || releaseMarks.containsMatchIn(title)
        return if (release) MediaGuess.Film(clean.name, clean.year) else MediaGuess.Unsure
    }
    if (cleanTitle(title).isFile) return MediaGuess.Skip

    if (streaming != null) {
        val unnamed = name.isEmpty() || name.equals(streaming, ignoreCase = true)
        return if (unnamed) MediaGuess.Unnamed(streaming) else MediaGuess.Title(name)
    }
    return MediaGuess.Unsure
}
