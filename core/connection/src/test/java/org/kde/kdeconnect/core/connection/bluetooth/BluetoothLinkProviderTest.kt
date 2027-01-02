/*
 * SPDX-FileCopyrightText: 2027 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.security.cert.Certificate
import java.security.cert.CertificateException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.connection.ConnectionReceiver
import org.kde.kdeconnect.core.testing.testDispatchers

class BluetoothLinkProviderTest {

    private val receiver = mockk<ConnectionReceiver>(relaxed = true)
    private val provider = BluetoothLinkProvider(
        context = mockk<Context>(),
        dispatchers = testDispatchers(),
        localIdentity = mockk(),
        trustedDevices = mockk(),
    ).also { it.addConnectionReceiver(receiver) }

    private fun link(linkCertificate: Certificate) = mockk<BluetoothLink>(relaxed = true) {
        every { deviceId } returns "a"
        every { deviceInfo.certificate } returns linkCertificate
    }

    @Test
    fun aLinkWithAnotherCertificateDoesNotReplaceTheCurrentOne() {
        val current = link(mockk())
        val impostor = link(mockk())
        provider.addLink(current)

        assertThrows(CertificateException::class.java) { provider.addLink(impostor) }

        verify(exactly = 0) { current.disconnect() }
        verify(exactly = 0) { impostor.startListening() }
        verify(exactly = 0) { receiver.onConnectionReceived(impostor) }
    }

    @Test
    fun aLinkWithTheSameCertificateReplacesTheCurrentOne() {
        val certificate = mockk<Certificate>()
        val current = link(certificate)
        val next = link(certificate)
        provider.addLink(current)

        provider.addLink(next)

        verify { current.disconnect() }
        verify { next.startListening() }
    }

    @Test
    fun aLinkTheDeviceRejectsIsForgotten() {
        val rejected = link(mockk())
        every { receiver.onConnectionReceived(rejected) } throws CertificateException()

        assertThrows(CertificateException::class.java) { provider.addLink(rejected) }

        assertFalse(provider.hasLink("a"))
        verify(exactly = 0) { rejected.startListening() }
        provider.addLink(link(mockk()))
        assertTrue(provider.hasLink("a"))
    }
}
