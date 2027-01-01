/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.composetext

import org.kde.kdeconnect.core.device.DeviceStatus

data class ComposeTextState(
    /** Null until it's read. */
    val device: DeviceStatus? = null,
    val text: String = "",
)
