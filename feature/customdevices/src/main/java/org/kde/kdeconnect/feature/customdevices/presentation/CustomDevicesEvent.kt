/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import org.kde.kdeconnect.core.connection.DeviceHost

sealed interface CustomDevicesEvent {
    data class DeviceDeleted(val host: DeviceHost) : CustomDevicesEvent
}
