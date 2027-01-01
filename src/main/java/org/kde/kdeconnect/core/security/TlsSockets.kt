/*
 * SPDX-FileCopyrightText: 2015 Vineet Garg <grg.vineet@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import android.annotation.SuppressLint
import java.net.Socket
import java.security.KeyStore
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import java.util.concurrent.ConcurrentHashMap
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import org.kde.kdeconnect.core.device.TrustedDevices

/** Secures the connections, checking the certificate of the devices that are paired. */
class TlsSockets(
    private val deviceKeys: DeviceKeys,
    private val deviceCertificate: DeviceCertificate,
    private val trustedDevices: TrustedDevices,
) {
    private class TrustedContext(val certificate: Certificate, val sslContext: SSLContext)

    private val trustedContexts = ConcurrentHashMap<String, TrustedContext>() // By device id

    private val untrustedContext: SSLContext by lazy { createContext(createKeyStore(), trustAllCerts) }

    @SuppressLint("CustomX509TrustManager", "TrustAllX509TrustManager")
    private val trustAllCerts: Array<TrustManager> = arrayOf(object : X509TrustManager {
        private val issuers = emptyArray<X509Certificate>()
        override fun getAcceptedIssuers(): Array<X509Certificate> = issuers
        override fun checkClientTrusted(certs: Array<X509Certificate?>?, authType: String?) = Unit
        override fun checkServerTrusted(certs: Array<X509Certificate?>?, authType: String?) = Unit
    })

    /** @throws CertificateException if the device should be trusted, but it has no certificate stored */
    @Throws(CertificateException::class)
    fun convertToSslSocket(socket: Socket, deviceId: String, isDeviceTrusted: Boolean, clientMode: Boolean): SSLSocket {
        val context = if (isDeviceTrusted) getTrustedContext(deviceId) else untrustedContext
        val sslSocket =
            context.socketFactory.createSocket(socket, socket.inetAddress.hostAddress, socket.port, true) as SSLSocket
        sslSocket.configure(isDeviceTrusted, clientMode)
        return sslSocket
    }

    /** Only reused while the device has the same certificate, as it can be paired again with another. */
    private fun getTrustedContext(deviceId: String): SSLContext {
        val certificate = trustedDevices.getCertificate(deviceId)
        val context = trustedContexts[deviceId]?.takeIf { it.certificate == certificate }
            ?: TrustedContext(certificate, createTrustedContext(deviceId, certificate))
                .also { trustedContexts[deviceId] = it }
        return context.sslContext
    }

    private fun createTrustedContext(deviceId: String, certificate: Certificate): SSLContext {
        val keyStore = createKeyStore()
        keyStore.setCertificateEntry(deviceId, certificate)
        val trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
        trustManagerFactory.init(keyStore)
        return createContext(keyStore, trustManagerFactory.trustManagers)
    }

    private fun createKeyStore(): KeyStore = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
        load(null, null)
        setKeyEntry("key", deviceKeys.keyPair.private, NO_PASSWORD, arrayOf(deviceCertificate.certificate))
    }

    private fun createContext(keyStore: KeyStore, trustManagers: Array<TrustManager>): SSLContext {
        val keyManagerFactory = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
        keyManagerFactory.init(keyStore, NO_PASSWORD)
        // Up to 1.2, since 1.3 seems to cause issues in some (older?) devices
        return SSLContext.getInstance("TLSv1.2").apply {
            init(keyManagerFactory.keyManagers, trustManagers, SecureRandomStrings.secureRandom)
        }
    }

    private fun SSLSocket.configure(isDeviceTrusted: Boolean, isClient: Boolean) {
        soTimeout = TIMEOUT_MILLIS
        useClientMode = isClient
        if (isClient) return
        if (isDeviceTrusted) {
            needClientAuth = true
        } else {
            wantClientAuth = true
        }
    }

    private companion object {
        const val TIMEOUT_MILLIS = 10 * 1000
        val NO_PASSWORD = CharArray(0)
    }
}
