/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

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
