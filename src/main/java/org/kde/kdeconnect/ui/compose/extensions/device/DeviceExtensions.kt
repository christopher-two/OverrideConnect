/*
 * SPDX-FileCopyrightText: 2026 Saul Cintero Chocarro <scintero@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.ui.compose.extensions.device

import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.Device
import org.kde.kdeconnect.DeviceType
import org.kde.kdeconnect.ui.compose.icons.AppIcons
import org.kde.kdeconnect.ui.compose.model.device.DeviceUiModel
import org.kde.kdeconnect_tp.R

val DeviceType.icon: ImageVector
    get() = when (this) {
        DeviceType.PHONE -> AppIcons.PhoneAndroid
        DeviceType.TABLET -> AppIcons.Tablet
        DeviceType.TV -> AppIcons.Tv
        DeviceType.LAPTOP -> AppIcons.Laptop
        DeviceType.DESKTOP -> AppIcons.DesktopWindows
    }

fun Device.toUiModel() = DeviceUiModel(
    id = deviceId,
    icon = deviceType.icon,
    name = name,
    summaryRes = if (compareProtocolVersion() > 0) R.string.protocol_version_newer else 0,
    isReachable = isReachable,
    isPaired = isPaired
)
