/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository

/** Adds a location, or changes the one that has the same folder. */
class SaveStorageLocationUseCase(
    private val storageLocationRepository: StorageLocationRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(deviceId: String, location: StorageLocation) = withContext(dispatchers.io) {
        val locations = storageLocationRepository.observe(deviceId).first()
        val isKnown = locations.any { it.folder.uri == location.folder.uri }
        if (!isKnown) storageLocationRepository.keepAccess(location.folder)
        storageLocationRepository.save(
            deviceId,
            if (isKnown) {
                locations.map { if (it.folder.uri == location.folder.uri) location else it }
            } else {
                locations + location
            },
        )
    }
}
