/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

import org.kde.kdeconnect.core.device.DeviceStatus

data class Touchpad(
    val device: DeviceStatus,
    /** Some devices take the mouse but not the keyboard. */
    val isKeyboardSupported: Boolean,
    val settings: TouchpadSettings,
)
