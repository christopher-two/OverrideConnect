/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.model

import org.kde.kdeconnect.core.device.DeviceStatus

data class Presentation(
    val device: DeviceStatus,
    val usesVolumeKeys: Boolean,
    /** From 0 to 100. */
    val pointerSensitivity: Int,
)
