/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.format

import org.kde.kdeconnect.feature.media.domain.model.Film
import org.kde.kdeconnect.feature.media.domain.model.Lyrics


/** What is sent when sharing a song: its name, and its address if the player told us one. */
internal fun songShareText(title: String, artist: String, url: String? = null): String {
    val name = listOf(title, artist).filter { it.isNotBlank() }.joinToString(" – ")
    return listOfNotNull(name, url?.takeIf { it.isNotBlank() }).joinToString("\n")
}

/** The whole lyrics under the name of the song, or null when there are no words to share. */
internal fun lyricsShareText(title: String, artist: String, lyrics: Lyrics?): String? {
    val lines = when (lyrics) {
        is Lyrics.Synced -> lyrics.lines.map { if (it.isBreak) "" else it.text }
        is Lyrics.Plain -> lyrics.lines
        else -> return null
    }
    return songShareText(title, artist) + "\n\n" + lines.joinToString("\n").trim()
}

internal fun filmShareText(film: Film): String = film.name + "\n" + film.pageUrl
