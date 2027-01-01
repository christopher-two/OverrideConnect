/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices

import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.feature.customdevices.domain.repository.HostReachabilityRepository

class FakeHostReachabilityRepository(
    private val latencies: Map<String, Long> = emptyMap(),
) : HostReachabilityRepository {

    override fun ping(host: DeviceHost): Long? = latencies[host.value]
}
