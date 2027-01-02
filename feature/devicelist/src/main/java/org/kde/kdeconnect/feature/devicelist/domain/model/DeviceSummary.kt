/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.domain.model

import org.kde.kdeconnect.core.protocol.DeviceType

/** What the list tells about a device. */
data class DeviceSummary(
    val id: String,
    val name: String,
    val type: DeviceType,
    val isReachable: Boolean,
    val isPaired: Boolean,
    /** Its version of the protocol is newer than ours, so it may not work well. */
    val hasNewerProtocol: Boolean = false,
    /** Null while it isn't known. */
    val batteryPercent: Int? = null,
    val canReceiveFiles: Boolean = false,
    val canControlMedia: Boolean = false,
)
