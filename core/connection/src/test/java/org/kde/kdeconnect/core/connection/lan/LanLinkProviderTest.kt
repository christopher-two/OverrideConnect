/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.content.Context
import androidx.core.content.ContextCompat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkClass
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import java.security.cert.Certificate
import java.security.cert.CertificateException
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.ConnectionReceiver
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.testing.testDispatchers

class LanLinkProviderTest {

    private val context = mockk<Context>()
    private val goodCertificate = mockk<Certificate>()
    private val addedLinks = mutableListOf<BaseLink>()

    /** Accepts only the links with the certificate of the device, as the device itself does. */
    private val receiver = mockk<ConnectionReceiver> {
        every { onConnectionReceived(any()) } answers {
            val link = firstArg<BaseLink>()
            if (link.deviceInfo.certificate != goodCertificate) throw CertificateException()
            addedLinks.add(link)
        }
        every { onConnectionLost(any()) } answers { addedLinks.remove(firstArg<BaseLink>()) }
    }

    @Before
    fun setUp() {
        mockkStatic(ContextCompat::class)
        every { ContextCompat.getSystemService(context, any<Class<Any>>()) } answers {
            mockkClass(secondArg<Class<Any>>().kotlin, relaxed = true)
        }
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun deviceInfo(certificate: Certificate) =
        DeviceInfo("a", certificate, "Test", DeviceType.PHONE, 8, null, null)

    @Test
    fun aNewLinkWithAnotherCertificateIsRejected() {
        // The dispatcher never runs, so that the links don't read from their sockets
        val provider = LanLinkProvider(
            context = context,
            networkTrustPolicy = mockk(),
            customDeviceHosts = mockk(),
            dispatchers = testDispatchers(StandardTestDispatcher()),
            localIdentity = mockk(),
            trustedDevices = mockk(),
            tlsSockets = mockk(),
        )
        provider.addConnectionReceiver(receiver)
        provider.addOrUpdateLink(mockk<SSLSocket>(relaxed = true), 0, deviceInfo(goodCertificate))
        provider.onConnectionLost(addedLinks.single())

        val badSocket = mockk<SSLSocket>(relaxed = true)
        provider.addOrUpdateLink(badSocket, 0, deviceInfo(mockk()))

        assertEquals(0, addedLinks.size)
        verify { badSocket.close() }

        // The rejected link is forgotten, so a good one is added as new
        provider.addOrUpdateLink(mockk<SSLSocket>(relaxed = true), 0, deviceInfo(goodCertificate))
        assertEquals(1, addedLinks.size)
    }
}
