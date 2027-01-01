/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.repository

/** What the app asks of a device. Nothing happens if the device isn't known. */
interface DeviceControlRepository {

    fun requestPairing(deviceId: String)

    fun unpair(deviceId: String)

    /** For when the app already shows what the notification tells. */
    fun hidePairingNotification(deviceId: String)

    fun togglePlayback(deviceId: String, playerName: String)
}
