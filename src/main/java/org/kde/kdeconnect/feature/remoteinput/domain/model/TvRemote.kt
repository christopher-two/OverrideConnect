/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

import org.kde.kdeconnect.core.device.DeviceStatus

data class TvRemote(
    val device: DeviceStatus,
    val showsHome: Boolean,
    val showsBack: Boolean,
    val showsClose: Boolean,
)
