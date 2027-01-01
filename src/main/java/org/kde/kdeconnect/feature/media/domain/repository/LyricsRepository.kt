/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.SongKey

interface LyricsRepository {

    /** Nothing may be looked up until the user has turned it on. */
    fun observeEnabled(): Flow<Boolean>

    fun setEnabled(isEnabled: Boolean)

    /** What was already found, without asking anyone. */
    fun findKnown(song: SongKey): Lyrics?

    /** Tells the title, artist, album and length of the song to an outside service. */
    suspend fun lookUp(song: SongKey): Lyrics
}
