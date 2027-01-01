/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.model.HostError

data class HostFormState(
    val text: String = "",
    val error: HostError? = null,
    /** The host being edited, or null when adding a new one. */
    val editedHost: DeviceHost? = null,
)
