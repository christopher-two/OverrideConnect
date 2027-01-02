/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.components

import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.protocol.DeviceType

val DeviceType.icon: ImageVector
    get() = when (this) {
        DeviceType.PHONE -> AppIcons.PhoneAndroid
        DeviceType.TABLET -> AppIcons.Tablet
        DeviceType.TV -> AppIcons.Tv
        DeviceType.LAPTOP -> AppIcons.Laptop
        DeviceType.DESKTOP -> AppIcons.DesktopWindows
    }
