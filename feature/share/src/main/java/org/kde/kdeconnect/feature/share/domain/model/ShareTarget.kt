/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.domain.model

import org.kde.kdeconnect.core.protocol.DeviceType

data class ShareTarget(
    val id: String,
    val name: String,
    val type: DeviceType,
    val isReachable: Boolean,
)
