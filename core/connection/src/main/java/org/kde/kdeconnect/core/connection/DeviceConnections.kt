/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

/** What the app can ask of the service that keeps the devices connected. */
interface DeviceConnections {

    /** Looks for devices again. Starts the service if it isn't running. */
    fun refresh()
}
