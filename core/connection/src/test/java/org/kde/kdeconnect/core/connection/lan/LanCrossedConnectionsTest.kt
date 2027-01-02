/*
 * SPDX-FileCopyrightText: 2026 Albert Vaca Cintora <albertvaka@gmail.com>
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
import io.mockk.slot
import io.mockk.unmockkAll
import io.mockk.verify
import java.io.IOException
import java.io.OutputStream
import java.security.cert.Certificate
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.ConnectionReceiver
import org.kde.kdeconnect.core.connection.SendResult
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.testing.testDispatchers

class LanCrossedConnectionsTest {

    private val context = mockk<Context>()
    private val certificate = mockk<Certificate>()
    private val receiver = mockk<ConnectionReceiver>(relaxed = true)
    private lateinit var provider: LanLinkProvider

    @Before
    fun setUp() {
        mockkStatic(ContextCompat::class)
        every { ContextCompat.getSystemService(context, any<Class<Any>>()) } answers {
            mockkClass(secondArg<Class<Any>>().kotlin, relaxed = true)
        }
        // The dispatcher never runs, so that the links don't read from their sockets
        provider = LanLinkProvider(
            context = context,
            networkTrustPolicy = mockk(),
            customDeviceHosts = mockk(),
            dispatchers = testDispatchers(StandardTestDispatcher()),
            localIdentity = mockk(),
            trustedDevices = mockk(),
            tlsSockets = mockk(),
        )
        provider.addConnectionReceiver(receiver)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun createSocket(): SSLSocket {
        var closed = false
        return mockk {
            every { isClosed } answers { closed }
            every { close() } answers { closed = true }
        }
    }

    private fun addLink(socket: SSLSocket, connectionNumber: Long) {
        val deviceInfo = DeviceInfo("a", certificate, "Peer", DeviceType.DESKTOP, 8, null, null)
        provider.addOrUpdateLink(socket, connectionNumber, deviceInfo)
    }

    private fun link(): BaseLink {
        val link = slot<BaseLink>()
        verify { receiver.onConnectionReceived(capture(link)) }
        return link.captured
    }

    private fun send() = link().sendPacket(NetworkPacket("kdeconnect.ping"), mockk(relaxed = true), true)

    private fun assertKept(kept: SSLSocket, closed: SSLSocket) {
        assertFalse(kept.isClosed)
        assertTrue(closed.isClosed)
        verify(exactly = 1) { receiver.onConnectionReceived(any()) }
        verify(exactly = 0) { receiver.onConnectionLost(any()) }
    }

    @Test
    fun theHighestConnectionIsKeptWhenItIsTheFirst() {
        val higher = createSocket()
        val lower = createSocket()
        addLink(higher, 2)
        addLink(lower, 1)
        assertKept(higher, closed = lower)
    }

    @Test
    fun theHighestConnectionIsKeptWhenItIsTheLast() {
        val higher = createSocket()
        val lower = createSocket()
        addLink(lower, 1)
        addLink(higher, 2)
        assertKept(higher, closed = lower)
    }

    @Test
    fun aClosedConnectionIsReplaced() {
        val higher = createSocket()
        val lower = createSocket()
        addLink(higher, 2)
        higher.close()
        addLink(lower, 1)
        assertKept(lower, closed = higher)
    }

    @Test
    fun aWriteThatFailsBecauseTheSocketWasReplacedDoesNotCloseTheNewOne() {
        val old = createSocket()
        val new = createSocket()
        every { old.outputStream } returns object : OutputStream() {
            override fun write(b: Int) {
                addLink(new, 2)
                throw IOException("Socket closed")
            }
        }
        addLink(old, 1)

        assertEquals(SendResult.NOT_SENT, send())
        assertKept(new, closed = old)
    }

    @Test
    fun aWriteThatFailsClosesTheConnection() {
        val socket = createSocket()
        every { socket.outputStream } throws IOException("Broken pipe")
        addLink(socket, 1)

        assertEquals(SendResult.NOT_SENT, send())
        assertTrue(socket.isClosed)
    }
}
