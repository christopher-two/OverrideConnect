/*
 * SPDX-FileCopyrightText: 2026 Tanish Ranjan <tanishranjan4@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import org.kde.kdeconnect.core.connection.DeviceHost
import java.util.UUID

data class CustomDeviceUiModel(
    val host: DeviceHost,
    val pingState: PingState = PingState.InProgress,
    /** New each time the host is listed, so a restored row doesn't come back with the state of the one swiped away. */
    val id: String = UUID.randomUUID().toString(),
)
