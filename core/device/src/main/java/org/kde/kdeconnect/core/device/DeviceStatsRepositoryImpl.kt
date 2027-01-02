/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import android.os.Build

class DeviceStatsRepositoryImpl(private val deviceStats: DeviceStats) : DeviceStatsRepository {

    override fun getStats(deviceId: String): String? =
        if (Build.VERSION.SDK_INT > Build.VERSION_CODES.N) deviceStats.getStatsForDevice(deviceId) else null
}
