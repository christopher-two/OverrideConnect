/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import org.kde.kdeconnect.core.device.DeviceStatsRepository

class FakeDeviceStatsRepository : DeviceStatsRepository {
    override fun getStats(deviceId: String): String = "stats of $deviceId"
}
