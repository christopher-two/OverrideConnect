/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** What the player shows about the film or series. */
sealed interface MediaInfo {

    /** Whether the user said what it is, rather than its title. */
    val isChosenByHand: Boolean

    /** The one that the colors of the screen come from. */
    val themePicture: CatalogPicture?

    /** What can be shown in place of the picture of the video. */
    val stillPicture: CatalogPicture?

    data class Series(
        val show: Show,
        val season: Int,
        val episode: Int,
        val episodes: List<Episode>,
        override val isChosenByHand: Boolean,
    ) : MediaInfo {
        val current: Episode?
            get() = episodes.find { it.number == episode }
        val next: Episode?
            get() = episodes.find { it.number == episode + 1 }
        override val themePicture: CatalogPicture?
            get() = show.image
        override val stillPicture: CatalogPicture?
            get() = current?.still
    }

    data class Movie(
        val film: Film,
        val recommended: List<Film>,
        override val isChosenByHand: Boolean,
    ) : MediaInfo {
        override val themePicture: CatalogPicture?
            get() = film.backdrop ?: film.image
        override val stillPicture: CatalogPicture?
            get() = film.backdrop
    }
}
