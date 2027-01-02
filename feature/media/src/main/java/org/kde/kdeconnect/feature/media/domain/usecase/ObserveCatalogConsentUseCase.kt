/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.media.domain.repository.CatalogRepository

class ObserveCatalogConsentUseCase(
    private val catalogRepository: CatalogRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null while the user hasn't answered whether titles may be looked up. */
    operator fun invoke(): Flow<Boolean?> =
        catalogRepository.observeConsent().distinctUntilChanged().flowOn(dispatchers.io)
}
