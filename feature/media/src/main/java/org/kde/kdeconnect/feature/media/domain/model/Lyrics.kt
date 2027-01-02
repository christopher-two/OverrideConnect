/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

sealed interface Lyrics {
    /** Verses with the moment each one starts. */
    data class Synced(val lines: List<LyricLine>) : Lyrics

    /** Only the text is known. */
    data class Plain(val lines: List<String>) : Lyrics

    data object Instrumental : Lyrics

    data object NotFound : Lyrics

    /** The service could not be reached. Asking again may work. */
    data object Failed : Lyrics
}
