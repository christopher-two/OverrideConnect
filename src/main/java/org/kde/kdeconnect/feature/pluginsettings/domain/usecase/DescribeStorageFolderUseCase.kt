/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository

/** What a folder that was just picked is, and how it could be called. */
class DescribeStorageFolderUseCase(private val storageLocationRepository: StorageLocationRepository) {

    operator fun invoke(uri: String): StorageLocation = storageLocationRepository.describe(uri)
}
