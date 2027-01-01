/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad

import org.kde.kdeconnect.feature.remoteinput.domain.model.Touchpad

data class TouchpadState(
    /** Null until it's read. */
    val touchpad: Touchpad? = null,
)
