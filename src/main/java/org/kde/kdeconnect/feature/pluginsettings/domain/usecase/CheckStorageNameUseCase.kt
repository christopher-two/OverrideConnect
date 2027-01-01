/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageNameError

/** The names are folders for the computers, so there can't be two that are the same. */
class CheckStorageNameUseCase {

    /** @param editing the location that is going to be called [name], if it isn't a new one */
    operator fun invoke(
        name: String,
        locations: List<StorageLocation>,
        editing: StorageLocation?,
    ): StorageNameError? = when {
        name.isEmpty() -> StorageNameError.Empty
        locations.any { it.name == name && it.folder.uri != editing?.folder?.uri } -> StorageNameError.AlreadyUsed
        else -> null
    }
}
