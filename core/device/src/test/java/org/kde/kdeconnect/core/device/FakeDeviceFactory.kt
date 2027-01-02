/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import org.kde.kdeconnect.core.connection.BaseLink
import java.security.cert.CertificateException
import org.kde.kdeconnect.core.testing.FakeDevice

class FakeDeviceFactory(vararg fakes: Pair<String, FakeDevice>) : DeviceFactory {

    private val fakes = fakes.toMap()

    override fun createRemembered(deviceId: String): Device =
        fakes[deviceId]?.device ?: throw CertificateException("No certificate stored for $deviceId")

    override fun createDiscovered(link: BaseLink): Device {
        val fake = fakes.getValue(link.deviceId)
        fake.links.add(link)
        return fake.device
    }
}
