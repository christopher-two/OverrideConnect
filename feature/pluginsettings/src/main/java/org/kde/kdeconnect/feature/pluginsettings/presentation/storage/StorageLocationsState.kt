/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage

import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation

data class StorageLocationsState(
    val locations: List<StorageLocation> = emptyList(),
    /** The folders that are marked to be deleted, or null if none is being chosen. */
    val selectedUris: Set<String>? = null,
    /** Null while none is being added or changed. */
    val editor: StorageLocationEditor? = null,
)
