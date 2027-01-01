/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices

import org.kde.kdeconnect.core.connection.DeviceHost

fun hosts(vararg hosts: String): List<DeviceHost> = hosts.map { requireNotNull(DeviceHost.parse(it)) }

fun host(host: String): DeviceHost = hosts(host).single()
