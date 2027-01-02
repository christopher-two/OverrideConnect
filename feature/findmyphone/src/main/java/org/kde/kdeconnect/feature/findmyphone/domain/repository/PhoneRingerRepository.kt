/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.domain.repository

/** Makes this phone ring because of a device. Does nothing if the device can't ask for it. */
interface PhoneRingerRepository {

    fun getDeviceName(deviceId: String): String?

    fun start(deviceId: String)

    fun stop(deviceId: String)
}
