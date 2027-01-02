/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.storage

import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation

sealed interface StorageLocationsAction {
    data object Add : StorageLocationsAction

    /** Opens it, or marks it if there are others marked. */
    data class Press(val location: StorageLocation) : StorageLocationsAction
    data class LongPress(val location: StorageLocation) : StorageLocationsAction
    data object StopSelecting : StorageLocationsAction
    data object DeleteSelected : StorageLocationsAction

    data class PickFolder(val uri: String) : StorageLocationsAction
    data class ChangeName(val name: String) : StorageLocationsAction
    data object Save : StorageLocationsAction
    data object CloseEditor : StorageLocationsAction
}
