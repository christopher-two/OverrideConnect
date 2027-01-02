/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice

interface CommandWidgetRepository {

    /** The paired devices, by name. */
    fun observeDevices(): Flow<List<WidgetDevice>>

    fun assignDevice(widgetId: Int, deviceId: String)
}
