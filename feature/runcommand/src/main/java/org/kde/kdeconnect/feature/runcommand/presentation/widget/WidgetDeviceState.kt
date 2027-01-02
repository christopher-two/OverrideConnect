/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.widget

import org.kde.kdeconnect.feature.runcommand.domain.model.WidgetDevice

data class WidgetDeviceState(
    /** Null until they're read. */
    val devices: List<WidgetDevice>? = null,
)
