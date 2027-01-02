/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage

import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageFolder
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageNameError

/**
 * @param editing the location that is being changed, or null if it's a new one
 * @param folder null until it's chosen
 */
data class StorageLocationEditor(
    val editing: StorageLocation? = null,
    val folder: StorageFolder? = editing?.folder,
    val name: String = editing?.name.orEmpty(),
    val nameError: StorageNameError? = null,
    /** Whether the folder that was picked last is already in another location. */
    val isFolderTaken: Boolean = false,
) {
    val canSave: Boolean
        get() = folder != null && name.isNotEmpty() && nameError == null
}
