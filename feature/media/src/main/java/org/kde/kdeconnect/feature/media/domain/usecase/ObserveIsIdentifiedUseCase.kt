/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class ObserveIsIdentifiedUseCase(
    private val catalogRepository: CatalogRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Whether the user said which film or series it is, whatever the player reports. */
    operator fun invoke(query: CatalogQuery): Flow<Boolean> {
        if (!catalogRepository.isAvailable || query.title.isEmpty()) return flowOf(false)
        return catalogRepository.observePick(query).map { it != null }.distinctUntilChanged().flowOn(dispatchers.io)
    }
}
