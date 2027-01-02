/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.util.Log
import kotlinx.serialization.SerializationException
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.security.TrustedDevices

/** Reads the identity that starts each connection, and decides whether to go on with it. */
internal class IdentityReader(
    private val localIdentity: LocalIdentity,
    private val trustedDevices: TrustedDevices,
    private val networkTrustPolicy: NetworkTrustPolicy,
    private val rateLimiter: ConnectionRateLimiter<String> = ConnectionRateLimiter(),
) {
    /** The identity in [message], or null if the connection has to be refused. */
    fun read(message: String): ReceivedIdentity? {
        val packet = parse(message) ?: return null
        val deviceId = packet.getString("deviceId")
        if (deviceId == localIdentity.id) {
            return null // My own broadcast
        }
        if (rateLimiter.isTooSoon(deviceId)) {
            Log.i(TAG, "Discarding second packet from the same device $deviceId received too quickly")
            return null
        }
        val isDeviceTrusted = trustedDevices.isTrusted(deviceId)
        if (!isDeviceTrusted && !networkTrustPolicy.isCurrentNetworkTrusted()) {
            Log.i(TAG, "Ignoring identity packet because the device is not trusted and I'm not on a trusted network.")
            return null
        }
        return ReceivedIdentity(packet, isDeviceTrusted)
    }

    private fun parse(message: String): NetworkPacket? {
        val packet = try {
            NetworkPacket.unserialize(message)
        } catch (e: SerializationException) {
            Log.w(TAG, "Invalid identity packet received: ${e.message}")
            return null
        }
        if (!DeviceInfo.isValidIdentityPacket(packet)) {
            Log.w(TAG, "Invalid identity packet received.")
            return null
        }
        return packet
    }

    private companion object {
        const val TAG = "KDE/IdentityReader"
    }
}
