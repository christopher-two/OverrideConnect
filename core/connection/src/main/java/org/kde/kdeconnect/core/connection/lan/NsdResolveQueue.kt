/*
 * SPDX-FileCopyrightText: 2023 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.util.Log

/** Resolves the services one by one, as the system refuses to do more at the same time. */
internal class NsdResolveQueue(private val nsdManager: NsdManager) {

    private val pending = ArrayDeque<PendingNsdResolve>() // The first one is being resolved

    @Synchronized
    fun resolveOrEnqueue(serviceInfo: NsdServiceInfo, listener: NsdManager.ResolveListener) {
        if (pending.any { it.serviceInfo.serviceName == serviceInfo.serviceName }) {
            Log.i(TAG, "Not enqueuing a new resolve request for the same service: ${serviceInfo.serviceName}")
            return
        }
        pending.addLast(PendingNsdResolve(serviceInfo, advancingAfter(listener)))
        if (pending.size == 1) {
            resolveFirst()
        }
    }

    /** Like [listener], but goes on with the next service after each answer. */
    private fun advancingAfter(listener: NsdManager.ResolveListener) = object : NsdManager.ResolveListener {
        override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) =
            answer { listener.onResolveFailed(serviceInfo, errorCode) }

        override fun onServiceResolved(serviceInfo: NsdServiceInfo) =
            answer { listener.onServiceResolved(serviceInfo) }
    }

    private fun answer(block: () -> Unit) {
        try {
            block()
        } catch (e: RuntimeException) {
            // What the other device announces can't stop the queue
            Log.e(TAG, "Couldn't handle a resolved service", e)
        } finally {
            resolveNext()
        }
    }

    @Synchronized
    private fun resolveNext() {
        pending.removeFirst()
        resolveFirst()
    }

    private fun resolveFirst() {
        pending.firstOrNull()?.let { nsdManager.resolveService(it.serviceInfo, it.listener) }
    }

    private companion object {
        const val TAG = "NsdResolveQueue"
    }
}
