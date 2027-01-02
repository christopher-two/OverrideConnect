/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

sealed interface DeviceAction {
    data object ScreenStarted : DeviceAction
    data object ScreenStopped : DeviceAction
    data object Refresh : DeviceAction
    data object RequestPairing : DeviceAction
    data object AcceptPairing : DeviceAction

    /** Says no to the other device. */
    data object RejectPairing : DeviceAction

    /** Takes back what this device asked for. */
    data object CancelPairing : DeviceAction
    data object Unpair : DeviceAction
    data object ShowEncryption : DeviceAction
    data object HideEncryption : DeviceAction
    data object TogglePlayback : DeviceAction
}
