/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist

import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceSummary

fun deviceSummary(
    id: String,
    name: String = id,
    isReachable: Boolean = true,
    isPaired: Boolean = true,
) = DeviceSummary(id, name, DeviceType.LAPTOP, isReachable, isPaired)
