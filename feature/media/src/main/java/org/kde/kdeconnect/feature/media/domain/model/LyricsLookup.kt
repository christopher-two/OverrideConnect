/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

sealed interface LyricsLookup {
    /** The user hasn't turned lyrics on. */
    data object Off : LyricsLookup
    data object NothingPlaying : LyricsLookup
    data object Loading : LyricsLookup
    data class Loaded(val lyrics: Lyrics) : LyricsLookup
}
