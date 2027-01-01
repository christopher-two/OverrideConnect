/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.connection

/** What the notification of the service tells about a device. */
data class ConnectedDevice(
    val id: String,
    val name: String,
    val hasCommands: Boolean,
)
