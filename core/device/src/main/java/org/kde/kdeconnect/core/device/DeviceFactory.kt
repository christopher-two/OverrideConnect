/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import org.kde.kdeconnect.core.connection.BaseLink
import java.security.cert.CertificateException

interface DeviceFactory {

    /** @throws CertificateException if the certificate stored for the device can't be used */
    fun createRemembered(deviceId: String): Device

    fun createDiscovered(link: BaseLink): Device
}
