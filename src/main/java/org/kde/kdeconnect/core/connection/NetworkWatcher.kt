/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import android.content.Context
import android.net.ConnectivityManager
import android.net.ConnectivityManager.NetworkCallback
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import androidx.core.content.getSystemService

/** Tells [onNetworkChange] when a network that can have devices comes, or null when one goes. */
class NetworkWatcher(
    context: Context,
    private val networkAvailability: NetworkAvailabilityImpl,
    private val onNetworkChange: (Network?) -> Unit,
) {
    private val connectivityManager = context.getSystemService<ConnectivityManager>()

    // All callbacks run on a dedicated thread that isn't the main thread
    private val callback = object : NetworkCallback() {
        private val availableNetworks = mutableSetOf<Network>()

        override fun onAvailable(network: Network) {
            Log.i(TAG, "Valid network available")
            synchronized(availableNetworks) {
                availableNetworks.add(network)
                networkAvailability.update(true)
            }
            onNetworkChange(network)
        }

        override fun onLost(network: Network) {
            Log.i(TAG, "Valid network lost")
            synchronized(availableNetworks) {
                availableNetworks.remove(network)
                networkAvailability.update(availableNetworks.isNotEmpty())
            }
            onNetworkChange(null)
        }
    }

    fun start() {
        networkAvailability.update(false) // There is no callback for not having any network
        connectivityManager?.registerNetworkCallback(createNonCellularRequest(), callback)
    }

    fun stop() {
        connectivityManager?.unregisterNetworkCallback(callback)
        networkAvailability.update(true) // Nobody is watching anymore
    }

    private fun createNonCellularRequest(): NetworkRequest = NetworkRequest.Builder().apply {
        // NetworkRequest.Builder requires NET_CAPABILITY_NOT_VPN by default.
        // Remove it so this request can match VPN networks as well.
        removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
        addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
        addTransportType(NetworkCapabilities.TRANSPORT_VPN)
        addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
        addTransportType(NetworkCapabilities.TRANSPORT_BLUETOOTH)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            addTransportType(NetworkCapabilities.TRANSPORT_WIFI_AWARE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            addTransportType(NetworkCapabilities.TRANSPORT_LOWPAN)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            addTransportType(NetworkCapabilities.TRANSPORT_USB)
        }
    }.build()

    private companion object {
        const val TAG = "NetworkWatcher"
    }
}
