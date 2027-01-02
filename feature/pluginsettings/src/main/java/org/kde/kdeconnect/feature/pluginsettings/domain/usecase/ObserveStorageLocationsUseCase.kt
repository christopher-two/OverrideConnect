/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository

class ObserveStorageLocationsUseCase(
    private val storageLocationRepository: StorageLocationRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(deviceId: String): Flow<List<StorageLocation>> = storageLocationRepository.observe(deviceId)
        .map { locations -> locations.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, StorageLocation::name)) }
        .flowOn(dispatchers.io)
}
