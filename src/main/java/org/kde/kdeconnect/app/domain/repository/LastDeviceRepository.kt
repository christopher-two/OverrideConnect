/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.domain.repository

/** The device that was open the last time, to open it again. */
interface LastDeviceRepository {

    fun getLastDeviceId(): String?

    fun setLastDeviceId(deviceId: String?)
}
