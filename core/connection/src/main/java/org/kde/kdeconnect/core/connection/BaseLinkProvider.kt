/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.connection

import android.net.Network
import androidx.annotation.WorkerThread
import java.security.cert.CertificateException
import java.util.concurrent.CopyOnWriteArrayList
import org.kde.kdeconnect.core.protocol.DeviceInfo

abstract class BaseLinkProvider {
    private val connectionReceivers = CopyOnWriteArrayList<ConnectionReceiver>()

    fun addConnectionReceiver(cr: ConnectionReceiver) {
        connectionReceivers.add(cr)
    }

    fun removeConnectionReceiver(cr: ConnectionReceiver): Boolean {
        return connectionReceivers.remove(cr)
    }

    /**
     * To be called from the child classes when a link to a new device is established
     *
     * @throws CertificateException if the link was rejected. The child class must close it and forget about it.
     */
    @WorkerThread
    @Throws(CertificateException::class)
    protected open fun onConnectionReceived(link: BaseLink) {
        // Log.i("KDE/LinkProvider", "onConnectionReceived")
        for (cr in connectionReceivers) {
            cr.onConnectionReceived(link)
        }
    }

    /**
     * To be called from the child classes when a link to an existing device is disconnected
     */
    @WorkerThread
    open fun onConnectionLost(link: BaseLink) {
        // Log.i("KDE/LinkProvider", "connectionLost")
        for (cr in connectionReceivers) {
            cr.onConnectionLost(link)
        }
    }

    /**
     * To be called from the child classes when we discover new DeviceInfo for an already linked device.
     */
    @WorkerThread
    protected open fun onDeviceInfoUpdated(deviceInfo: DeviceInfo) {
        for (cr in connectionReceivers) {
            cr.onDeviceInfoUpdated(deviceInfo)
        }
    }

    abstract fun onStart()
    abstract fun onStop()
    abstract fun onNetworkChange(network: Network?)
    abstract val name: String
    abstract val priority: Int
}
