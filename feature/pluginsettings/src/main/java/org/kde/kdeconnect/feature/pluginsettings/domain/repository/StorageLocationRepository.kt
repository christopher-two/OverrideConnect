/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageFolder
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation

interface StorageLocationRepository {

    /** Emits an empty list while the device isn't there. */
    fun observe(deviceId: String): Flow<List<StorageLocation>>

    fun save(deviceId: String, locations: List<StorageLocation>)

    /** Reads what the picker answered. The name is the one that the folder suggests. */
    fun describe(uri: String): StorageLocation

    /** Keeps [folder] within reach once the app closes. */
    fun keepAccess(folder: StorageFolder)

    fun releaseAccess(folder: StorageFolder)
}
