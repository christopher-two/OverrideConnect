/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.guess

import org.kde.kdeconnect.feature.media.domain.model.MediaTitle

private val releaseTags = Regex(
    "(?i)\\b(2160p|1440p|1080p|720p|480p|4k|uhd|hdr|blu-?ray|bdrip|brrip|web-?dl|web-?rip|hdtv|dvdrip|x26[45]|h ?26[45]|hevc|remux)\\b"
)
private val resolution = Regex("(?i)\\b(2160p|1440p|1080p|720p|480p|4k)\\b")
private val releaseYear = Regex("\\b(19|20)\\d{2}\\b")

/** Turns a file name such as `A.Film.2024.1080p.mkv` into its parts. Other titles stay as they are. */
fun cleanTitle(title: String): MediaTitle {
    if (!isVideoFile(title) && !isAudioFile(title)) return MediaTitle(title)

    var name = title.substringAfterLast('/').substringBeforeLast('.')
    // Dots and underscores stand for spaces only when there are no real ones
    name = name.replace('_', ' ')
    if (!name.trim().contains(' ')) name = name.replace('.', ' ')

    val quality = listOfNotNull(resolution.find(name)?.value?.lowercase(), extensionOf(title).uppercase()).joinToString(" · ")
    releaseTags.find(name)?.let { if (it.range.first > 0) name = name.substring(0, it.range.first) }
    // The last year that isn't the start of the name: "2001 A Space Odyssey" is not from 2001
    val year = releaseYear.findAll(name).lastOrNull { it.range.first > 0 }
    if (year != null) name = name.substring(0, year.range.first)

    name = name.trim().trimEnd('-', '(', '[', ' ').trimStart(' ', '-')
    return MediaTitle(name.ifEmpty { title }, year?.value, quality, isFile = true)
}
