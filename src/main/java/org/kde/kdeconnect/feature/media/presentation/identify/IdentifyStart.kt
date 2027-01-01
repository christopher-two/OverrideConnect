/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

import org.kde.kdeconnect.feature.media.domain.guess.guessMedia
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.MediaGuess
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo

/** What the user starts from to say what is playing. */
data class IdentifyStart(
    val queryKey: String,
    /** The site that the title names, if that's all it says. */
    val site: String? = null,
    val name: String = "",
    val seriesId: Int? = null,
    val season: Int = 0,
    val episode: Int = 0,
)

/** With what was recognized already written. */
internal fun identifyStartOf(query: CatalogQuery, lookup: CatalogLookup): IdentifyStart {
    val start = IdentifyStart(query.key, site = (lookup as? CatalogLookup.Identify)?.site)
    when (val info = (lookup as? CatalogLookup.Found)?.info) {
        is MediaInfo.Series -> return start.copy(
            name = info.show.name,
            seriesId = info.show.id,
            season = info.season,
            episode = info.episode,
        )
        is MediaInfo.Movie -> return start.copy(name = info.film.name)
        null -> Unit
    }
    return when (val guess = guessMedia(query.title, query.url)) {
        is MediaGuess.Episode -> start.copy(name = guess.show, season = guess.season, episode = guess.episode)
        is MediaGuess.Film -> start.copy(name = guess.name)
        is MediaGuess.Title -> start.copy(name = guess.name)
        is MediaGuess.Unnamed, MediaGuess.Unsure, MediaGuess.Skip -> start
    }
}
