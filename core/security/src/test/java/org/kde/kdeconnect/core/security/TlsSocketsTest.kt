/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import io.mockk.unmockkAll
import java.io.IOException
import java.security.cert.Certificate
import java.security.cert.CertificateException
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLSocket
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.testing.FakeIdentity
import org.kde.kdeconnect.core.testing.SocketPair

/** With real connections between two devices, each with its own keys. */
class TlsSocketsTest {

    private lateinit var phone: FakeIdentity
    private lateinit var laptop: FakeIdentity

    @Before
    fun setup() {
        FakeIdentity.mockBase64()
        phone = FakeIdentity()
        laptop = FakeIdentity()
    }

    @After
    fun cleanup() = unmockkAll()

    /** What the phone sees of [other] after sending each other a byte. Throws if either doesn't trust the other. */
    private fun connect(other: FakeIdentity, areTrusted: Boolean, otherId: String = other.id.value): Certificate =
        SocketPair().use { sockets ->
            val near = phone.sockets.convertToSslSocket(sockets.near, otherId, areTrusted, clientMode = true)
            val far = other.sockets.convertToSslSocket(sockets.far, phone.id.value, areTrusted, clientMode = false)
            val answer = CompletableFuture.runAsync { exchangeByte(far) }
            try {
                exchangeByte(near)
                answer.get(10, TimeUnit.SECONDS)
                assertEquals(phone.certificate.certificate, far.session.peerCertificates.first())
                near.session.peerCertificates.first()
            } finally {
                near.close()
                far.close()
            }
        }

    private fun exchangeByte(socket: SSLSocket) {
        socket.outputStream.write(1)
        if (socket.inputStream.read() != 1) throw IOException("No answer")
    }

    @Test
    fun devicesThatAreNotPairedShowTheirCertificates() {
        assertEquals(laptop.certificate.certificate, connect(laptop, areTrusted = false))
    }

    @Test
    fun pairedDevicesConnectAsOftenAsTheyWant() {
        phone.pairWith(laptop)
        laptop.pairWith(phone)

        repeat(3) { assertEquals(laptop.certificate.certificate, connect(laptop, areTrusted = true)) }
    }

    @Test
    fun nobodyCanPassForAPairedDevice() {
        phone.pairWith(laptop)
        val impostor = FakeIdentity()
        impostor.pairWith(phone)

        assertThrows(IOException::class.java) { connect(impostor, areTrusted = true, otherId = laptop.id.value) }
    }

    @Test
    fun aDevicePairedAgainWithAnotherCertificateIsTheOneThatCounts() {
        phone.pairWith(laptop)
        laptop.pairWith(phone)
        connect(laptop, areTrusted = true)

        // The laptop was installed again: it says it's the same, but its keys are others
        val reinstalled = FakeIdentity()
        reinstalled.preferences.edit().putString("device_id_preference", laptop.id.value).apply()
        phone.trustedDevices.remove(laptop.id.value)
        phone.pairWith(reinstalled)
        reinstalled.pairWith(phone)

        assertEquals(reinstalled.certificate.certificate, connect(reinstalled, areTrusted = true))
        assertThrows(IOException::class.java) { connect(laptop, areTrusted = true) }
    }

    @Test
    fun aDeviceThatIsNoLongerPairedCannotConnectAsIfItWere() {
        phone.pairWith(laptop)
        laptop.pairWith(phone)
        connect(laptop, areTrusted = true)

        phone.trustedDevices.remove(laptop.id.value)

        assertThrows(CertificateException::class.java) { connect(laptop, areTrusted = true) }
    }
}
