/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.connection

import androidx.annotation.WorkerThread
import java.security.cert.CertificateException
import org.kde.kdeconnect.core.protocol.DeviceInfo

interface ConnectionReceiver {
    /**
     * @throws CertificateException if the link is rejected because its certificate isn't the one of the device
     */
    @WorkerThread
    @Throws(CertificateException::class)
    fun onConnectionReceived(link: BaseLink)

    @WorkerThread
    fun onDeviceInfoUpdated(deviceInfo: DeviceInfo)

    @WorkerThread
    fun onConnectionLost(link: BaseLink)
}
