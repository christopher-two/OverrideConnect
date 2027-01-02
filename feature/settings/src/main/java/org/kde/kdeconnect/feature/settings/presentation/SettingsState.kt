/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation

import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ConnectionSettings
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification

data class SettingsState(
    val deviceName: String = "",
    /** Null until it's read, as the next two. */
    val appearance: Appearance? = null,
    val connection: ConnectionSettings? = null,
    val notification: ServiceNotification? = null,
    /** Null while the device isn't being renamed. */
    val renameForm: RenameFormState? = null,
    /** Explains what the permissions are for, before asking for them. */
    val isBluetoothPermissionExplained: Boolean = false,
)
