/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.media.domain.model.LyricsLookup
import org.kde.kdeconnect.feature.media.domain.model.SongKey
import org.kde.kdeconnect.feature.media.domain.repository.LyricsRepository

class ObserveLyricsUseCase(
    private val lyricsRepository: LyricsRepository,
    private val dispatchers: AppDispatchers,
) {
    /** @param song null if nothing is playing */
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(song: SongKey?): Flow<LyricsLookup> =
        lyricsRepository.observeEnabled().distinctUntilChanged().transformLatest { isEnabled ->
            val known = song?.let(lyricsRepository::findKnown)
            when {
                !isEnabled -> emit(LyricsLookup.Off)
                song == null -> emit(LyricsLookup.NothingPlaying)
                known != null -> emit(LyricsLookup.Loaded(known))
                else -> {
                    emit(LyricsLookup.Loading)
                    // Players report a new song in several messages: let them settle
                    delay(SETTLE_MS)
                    emit(LyricsLookup.Loaded(lyricsRepository.lookUp(song)))
                }
            }
        }.flowOn(dispatchers.io)

    private companion object {
        const val SETTLE_MS = 600L
    }
}
