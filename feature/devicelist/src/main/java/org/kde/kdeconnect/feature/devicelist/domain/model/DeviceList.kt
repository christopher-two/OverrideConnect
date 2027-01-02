/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.model

data class DeviceList(
    /** Paired, and reachable right now. */
    val connected: List<DeviceSummary> = emptyList(),
    /** Reachable, but not paired. */
    val nearby: List<DeviceSummary> = emptyList(),
    /** Paired, but out of reach. */
    val remembered: List<DeviceSummary> = emptyList(),
    val hasDuplicateNames: Boolean = false,
)
