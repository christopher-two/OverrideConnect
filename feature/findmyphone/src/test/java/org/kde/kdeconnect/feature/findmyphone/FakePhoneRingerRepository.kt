/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone

import org.kde.kdeconnect.feature.findmyphone.domain.repository.PhoneRingerRepository

class FakePhoneRingerRepository(private val names: Map<String, String>) : PhoneRingerRepository {

    val ringingFor = mutableSetOf<String>()

    override fun getDeviceName(deviceId: String): String? = names[deviceId]

    override fun start(deviceId: String) {
        ringingFor += deviceId
    }

    override fun stop(deviceId: String) {
        ringingFor -= deviceId
    }
}
