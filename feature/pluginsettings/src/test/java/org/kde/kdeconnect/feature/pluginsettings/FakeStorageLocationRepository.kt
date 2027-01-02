/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageFolder
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository

/** The folders are their own URI without the scheme. */
class FakeStorageLocationRepository(vararg locations: StorageLocation) : StorageLocationRepository {

    val locations = MutableStateFlow(locations.toList())
    val keptUris = locations.map { it.folder.uri }.toMutableSet()

    override fun observe(deviceId: String): Flow<List<StorageLocation>> = locations

    override fun save(deviceId: String, locations: List<StorageLocation>) {
        this.locations.value = locations
    }

    override fun describe(uri: String): StorageLocation {
        val path = uri.removePrefix("content://")
        return StorageLocation(path, StorageFolder(uri, path))
    }

    override fun keepAccess(folder: StorageFolder) {
        keptUris += folder.uri
    }

    override fun releaseAccess(folder: StorageFolder) {
        keptUris -= folder.uri
    }
}
