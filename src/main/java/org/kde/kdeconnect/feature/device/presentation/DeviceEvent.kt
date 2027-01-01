/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

sealed interface DeviceEvent {

    /** There is nothing else to do here with the device, or it isn't known. */
    data object Close : DeviceEvent
    data object PairingSucceeded : DeviceEvent
}
