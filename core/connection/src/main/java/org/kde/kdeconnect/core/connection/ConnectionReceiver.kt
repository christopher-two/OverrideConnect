/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.connection

import androidx.annotation.WorkerThread
import org.kde.kdeconnect.core.protocol.DeviceInfo

interface ConnectionReceiver {
    @WorkerThread
    fun onConnectionReceived(link: BaseLink)

    @WorkerThread
    fun onDeviceInfoUpdated(deviceInfo: DeviceInfo)

    @WorkerThread
    fun onConnectionLost(link: BaseLink)
}
