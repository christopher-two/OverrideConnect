/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import kotlinx.coroutines.flow.Flow

/** The hosts the user added by hand, for devices that can't be discovered on their own. */
interface CustomDeviceHosts {

    fun getHosts(): List<DeviceHost>

    /** Emits the current hosts and then every change. */
    fun observeHosts(): Flow<List<DeviceHost>>
}
