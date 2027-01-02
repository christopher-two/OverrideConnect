/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.content.Context
import android.os.SystemClock
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLSocket
import kotlin.concurrent.thread
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLinkProvider
import org.kde.kdeconnect.core.connection.SendResult
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.PacketPayload
import org.kde.kdeconnect.core.protocol.ProtocolJson.json
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback
import org.kde.kdeconnect.core.security.TlsSockets
import org.kde.kdeconnect.core.security.TrustedDevices
import org.kde.kdeconnect.core.testing.SocketPair

class LanLinkTest {

    private val context = mockk<Context>()
    private val provider = mockk<BaseLinkProvider>(relaxed = true)
    private val info = mockk<DeviceInfo> { every { id } returns "a" }
    private val received = LinkedBlockingQueue<NetworkPacket>()
    private var isTrusted = true
    private val trustedDevices = mockk<TrustedDevices> { every { isTrusted("a") } answers { isTrusted } }
    private val tlsSockets = mockk<TlsSockets> {
        every { convertToSslSocket(any(), any(), any(), any()) } answers { secure(firstArg()) }
    }
    private lateinit var sockets: SocketPair

    @Before
    fun setup() {
        sockets = SocketPair()
        mockkStatic(SystemClock::class)
        every { SystemClock.elapsedRealtime() } answers { System.nanoTime() / 1_000_000 }
    }

    @After
    fun cleanup() {
        sockets.close()
        unmockkAll()
    }

    /** A socket that says it's secure, but isn't. */
    private fun secure(socket: Socket) = mockk<SSLSocket>(relaxed = true) {
        every { inputStream } returns socket.getInputStream()
        every { outputStream } returns socket.getOutputStream()
        every { remoteSocketAddress } returns socket.remoteSocketAddress
        every { close() } answers { socket.close() }
    }

    private fun link(socket: Socket = sockets.near) =
        LanLink(context, provider, info, secure(socket), AppDispatchers(), trustedDevices, tlsSockets)
            .also { it.addPacketReceiver(received::add) }

    private fun SocketPair.sendLine(line: String) = far.getOutputStream().write((line + "\n").toByteArray())

    private fun packet(type: String) = """{"id":0,"type":"$type","body":{}}"""

    private fun nextType() = received.poll(10, TimeUnit.SECONDS)?.type

    @Test
    fun givesTheReceiversEachPacket() {
        link().startListening()

        sockets.sendLine(packet("one"))
        sockets.sendLine(packet("two"))

        assertEquals("one", nextType())
        assertEquals("two", nextType())
    }

    @Test
    fun anUnpairedDeviceCannotSendLongPackets() {
        isTrusted = false
        val link = link()
        link.startListening()

        sockets.sendLine("x".repeat(64 * 1024 + 1))

        verify(timeout = 10_000) { provider.onConnectionLost(link) }
        assertTrue(received.isEmpty())
    }

    @Test
    fun theLinkIsLostWhenItsSocketCloses() {
        val link = link()
        link.startListening()

        sockets.far.close()

        verify(timeout = 10_000, exactly = 1) { provider.onConnectionLost(link) }
    }

    @Test
    fun theLinkOutlivesASocketThatIsReplaced() {
        val link = link()
        link.startListening()
        sockets.sendLine(packet("old"))
        assertEquals("old", nextType())

        SocketPair().use { newSockets ->
            link.reset(secure(newSockets.near), 0, info)
            newSockets.sendLine(packet("new"))
            assertEquals("new", nextType())
            Thread.sleep(600) // More than it waits for another socket
            verify(exactly = 0) { provider.onConnectionLost(any()) }
        }
    }

    @Test
    fun packetsSentAtTheSameTimeDoNotMix() {
        val link = link()
        val body = "y".repeat(50_000)
        val senders = List(8) { sender ->
            thread {
                repeat(5) {
                    link.sendPacket(NetworkPacket("type$sender").apply { set("text", body) }, Status(), true)
                }
            }
        }
        val reader = sockets.far.getInputStream().bufferedReader()
        val types = List(40) { NetworkPacket.unserialize(reader.readLine()).type }
        senders.forEach { it.join(10_000) }

        assertEquals(8, types.toSet().size)
    }

    @Test
    fun aPayloadIsSentToWhoeverComesForIt() {
        val data = ByteArray(700_000) { it.toByte() }
        val status = Status()
        val np = NetworkPacket("file").apply { payload = PacketPayload(data) }
        val sender = thread { link().sendPacket(np, status, true) }

        val header = json.parseToJsonElement(sockets.far.getInputStream().bufferedReader().readLine()).jsonObject
        val port = header.getValue("payloadTransferInfo").jsonObject.getValue("port").jsonPrimitive.int
        val content = Socket(InetAddress.getLoopbackAddress(), port).use { it.getInputStream().readBytes() }
        sender.join(10_000)

        assertEquals(data.size.toString(), header.getValue("payloadSize").jsonPrimitive.content)
        assertArrayEquals(data, content)
        assertEquals(listOf("progress 37", "success"), status.events.distinct().let { listOf(it.first(), it.last()) })
    }

    @Test
    fun theCallerDoesNotWaitForThePayloadUnlessItAsks() {
        val status = Status()
        val np = NetworkPacket("file").apply { payload = PacketPayload(ByteArray(10)) }

        assertEquals(SendResult.SENT, link().sendPacket(np, status, false))

        assertEquals("success", status.events.last())
        val header = json.parseToJsonElement(sockets.far.getInputStream().bufferedReader().readLine()).jsonObject
        val port = header.getValue("payloadTransferInfo").jsonObject.getValue("port").jsonPrimitive.int
        val content = Socket(InetAddress.getLoopbackAddress(), port).use { it.getInputStream().readBytes() }
        assertEquals(10, content.size)
    }

    @Test
    fun aPayloadIsFetchedFromThePortThatThePacketTells() {
        link().startListening()
        val server = ServerSocket(0, 1, InetAddress.getLoopbackAddress())
        thread { server.accept().use { it.getOutputStream().write("content".toByteArray()) } }

        sockets.sendLine(
            """{"id":0,"type":"file","body":{},"payloadSize":7,"payloadTransferInfo":{"port":${server.localPort}}}""",
        )

        val np = received.poll(10, TimeUnit.SECONDS)
        assertNotNull(np)
        assertEquals("content", String(np!!.payload!!.inputStream!!.readBytes()))
        server.close()
    }

    @Test
    fun aBrokenSocketMakesTheSendFail() {
        val status = Status()
        val link = link()
        sockets.near.close()

        assertEquals(SendResult.NOT_SENT, link.sendPacket(NetworkPacket("a"), status, true))

        assertTrue(status.failed.await(1, TimeUnit.SECONDS))
    }

    private class Status : SendPacketStatusCallback() {
        val events = CopyOnWriteArrayList<String>()
        val failed = CountDownLatch(1)

        override fun onSuccess() {
            events.add("success")
        }

        override fun onFailure(e: Throwable) {
            events.add("failure")
            failed.countDown()
        }

        override fun onPayloadProgressChanged(percent: Int) {
            events.add("progress $percent")
        }
    }
}
