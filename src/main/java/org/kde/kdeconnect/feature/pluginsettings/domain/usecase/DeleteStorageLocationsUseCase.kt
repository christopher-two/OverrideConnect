/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository

class DeleteStorageLocationsUseCase(
    private val storageLocationRepository: StorageLocationRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(deviceId: String, folderUris: Set<String>) = withContext(dispatchers.io) {
        val (deleted, kept) = storageLocationRepository.observe(deviceId).first()
            .partition { it.folder.uri in folderUris }
        deleted.forEach { storageLocationRepository.releaseAccess(it.folder) }
        storageLocationRepository.save(deviceId, kept)
    }
}
