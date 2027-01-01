/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.media.domain.guess.guessMedia
import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.MediaGuess
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class ObserveCatalogUseCase(
    private val catalogRepository: CatalogRepository,
    private val findMediaInfo: FindMediaInfoUseCase,
    private val dispatchers: AppDispatchers,
) {
    /** What is known about the film or series that is being watched. */
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(query: CatalogQuery): Flow<CatalogLookup> {
        if (!catalogRepository.isAvailable || query.title.isEmpty()) return flowOf(CatalogLookup.Hidden)
        val guess = guessMedia(query.title, query.url)
        val site = (guess as? MediaGuess.Unnamed)?.site
        var found: MediaInfo? = null
        return combine(
            catalogRepository.observeConsent().distinctUntilChanged(),
            catalogRepository.observePick(query),
            ::Pair,
        ).transformLatest { (isAllowed, pick) ->
            when {
                isAllowed == false || (pick == null && guess == MediaGuess.Skip) -> emit(CatalogLookup.Hidden)
                // Home videos and such are not worth asking about
                isAllowed == null ->
                    emit(if (guess == MediaGuess.Unsure) CatalogLookup.Identify() else CatalogLookup.Ask)
                pick == null && (guess == MediaGuess.Unsure || site != null) -> emit(CatalogLookup.Identify(site))
                else -> {
                    emit(found?.let(CatalogLookup::Found) ?: CatalogLookup.Hidden)
                    // Players report new media in several messages: let them settle
                    delay(SETTLE_MS)
                    found = findMediaInfo(guess, pick)
                    emit(found?.let(CatalogLookup::Found) ?: CatalogLookup.Identify(site))
                }
            }
        }.flowOn(dispatchers.io)
    }

    private companion object {
        const val SETTLE_MS = 600L
    }
}
