/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.util.Base64
import android.util.Log
import androidx.annotation.WorkerThread
import java.io.IOException
import java.io.InputStream
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import kotlinx.serialization.SerializationException
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.readLineBounded
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.security.CertificateReader
import org.kde.kdeconnect.core.security.TrustedDevices

/** The identities that both ends exchange. Unlike in LAN links, the certificate goes in the packet. */
internal class BluetoothIdentity(
    private val localIdentity: LocalIdentity,
    private val trustedDevices: TrustedDevices,
) {

    fun createPacket(): NetworkPacket {
        val info = localIdentity.info
        return info.toIdentityPacket().apply { set("certificate", encode(info.certificate)) }
    }

    /** Waits for the identity of the other end. Returns null if it isn't valid. */
    @WorkerThread
    @Throws(IOException::class, SerializationException::class, CertificateException::class)
    fun read(input: InputStream): DeviceInfo? {
        val packet = NetworkPacket.unserialize(readLineBounded(input, MAX_PACKET_SIZE))
        if (!DeviceInfo.isValidIdentityPacket(packet)) {
            Log.w(TAG, "Invalid identity packet received.")
            return null
        }
        val deviceInfo = DeviceInfo.fromIdentityPacketAndCert(packet, decode(packet.getString("certificate")))
        return deviceInfo.takeIf(::isCertificateValid)
    }

    private fun isCertificateValid(deviceInfo: DeviceInfo): Boolean {
        val certDeviceId = CertificateReader.getCommonName(deviceInfo.certificate as X509Certificate)
        if (certDeviceId != deviceInfo.id) {
            Log.w(TAG, "DeviceID in cert doesn't match deviceID in identity packet: ${deviceInfo.id} vs $certDeviceId")
            return false
        }
        if (trustedDevices.isTrusted(deviceInfo.id) &&
            deviceInfo.certificate != trustedDevices.getCertificate(deviceInfo.id)
        ) {
            Log.w(TAG, "Certificate doesn't match the one stored for trusted device ${deviceInfo.id}")
            return false
        }
        return true
    }

    private fun encode(certificate: Certificate): String =
        PEM_HEADER + Base64.encodeToString(certificate.encoded, Base64.DEFAULT) + "\n" + PEM_FOOTER

    @Throws(CertificateException::class)
    private fun decode(pem: String): Certificate {
        val base64 = pem.replace(PEM_HEADER, "").replace(PEM_FOOTER, "")
        return CertificateReader.parse(Base64.decode(base64, Base64.DEFAULT))
    }

    private companion object {
        const val TAG = "BluetoothIdentity"
        const val MAX_PACKET_SIZE = 512 * 1024
        const val PEM_HEADER = "-----BEGIN CERTIFICATE-----\n"
        const val PEM_FOOTER = "-----END CERTIFICATE-----\n"
    }
}
