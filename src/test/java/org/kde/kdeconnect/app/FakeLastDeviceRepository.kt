/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app

import org.kde.kdeconnect.app.domain.repository.LastDeviceRepository

class FakeLastDeviceRepository(private var deviceId: String? = null) : LastDeviceRepository {

    override fun getLastDeviceId(): String? = deviceId

    override fun setLastDeviceId(deviceId: String?) {
        this.deviceId = deviceId
    }
}
