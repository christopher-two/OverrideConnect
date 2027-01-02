/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.presentation.widget

sealed interface WidgetDeviceAction {
    data class ChooseDevice(val deviceId: String) : WidgetDeviceAction
}
