/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.media.domain.model.Lyrics
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.repository.LyricsRepository

class FakeLyricsRepository(isEnabled: Boolean) : LyricsRepository {

    private val isEnabled = MutableStateFlow(isEnabled)
    private val known = mutableMapOf<SongKey, Lyrics>()
    val asked = mutableListOf<SongKey>()
    var answer: Lyrics = Lyrics.NotFound

    override fun observeEnabled(): Flow<Boolean> = isEnabled

    override fun setEnabled(isEnabled: Boolean) {
        this.isEnabled.value = isEnabled
    }

    override fun findKnown(song: SongKey): Lyrics? = known[song]

    override suspend fun lookUp(song: SongKey): Lyrics {
        asked += song
        return answer.also { if (it != Lyrics.Failed) known[song] = it }
    }
}
