/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.SocketTimeoutException
import java.util.UUID
import javax.net.ssl.SSLSocket
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.connection.bluetooth.BluetoothLink
import org.kde.kdeconnect.core.connection.lan.LanLink
import org.kde.kdeconnect.core.connection.lan.openServerSocketOnFreePort
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.PacketPayload
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback
import org.kde.kdeconnect.core.testing.testDispatchers

/** A link closes the payload of what it sends, and leaves it open if another link still has to send it. */
class PayloadOwnershipTest {

    private class FakeFileStream(data: ByteArray) : InputStream() {
        private val stream = data.inputStream()
        var isClosed = false
            private set

        override fun read(): Int = if (isClosed) throw IOException("Stream closed") else stream.read()

        override fun close() {
            isClosed = true
        }
    }

    private class BrokenOutputStream : OutputStream() {
        override fun write(b: Int) = throw IOException("Broken pipe")
    }

    private val context = mockk<Context>()
    private val info = mockk<DeviceInfo> { every { id } returns "a" }
    private val stream = FakeFileStream(ByteArray(5000))
    private val packet = NetworkPacket("file").apply { payload = PacketPayload(stream, 5000) }
    private val callback = object : SendPacketStatusCallback() {
        override fun onSuccess() = Unit
        override fun onFailure(e: Throwable) = Unit
    }

    @Before
    fun setUp() {
        // The other end never comes for the payload
        mockkStatic("org.kde.kdeconnect.core.connection.lan.FreePortKt")
        every { openServerSocketOnFreePort(any()) } returns mockk(relaxed = true) {
            every { accept() } throws SocketTimeoutException()
        }
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    private fun lanLink(output: OutputStream = ByteArrayOutputStream()): LanLink {
        val socket = mockk<SSLSocket>(relaxed = true) { every { outputStream } returns output }
        return LanLink(context, mockk(), info, socket, testDispatchers(), mockk(), mockk())
    }

    private fun bluetoothLink(
        output: OutputStream = ByteArrayOutputStream(),
        payloadOutput: OutputStream = ByteArrayOutputStream(),
    ) = BluetoothLink(
        context = context,
        connection = mockk(relaxed = true) {
            every { newChannel() } returns UUID.randomUUID()
            every { getChannelOutputStream(any()) } returns payloadOutput
        },
        input = mockk(),
        output = output,
        remoteAddress = mockk(relaxed = true),
        deviceInfo = info,
        provider = mockk(relaxed = true),
        dispatchers = testDispatchers(),
    )

    @Test
    fun theLanLinkLeavesThePayloadOpenIfItCannotSendThePacket() {
        assertEquals(SendResult.NOT_SENT, lanLink(BrokenOutputStream()).sendPacket(packet, callback, true))
        assertFalse(stream.isClosed)
    }

    @Test
    fun theBluetoothLinkLeavesThePayloadOpenIfItCannotSendThePacket() {
        val link = bluetoothLink(output = BrokenOutputStream())

        assertEquals(SendResult.NOT_SENT, link.sendPacket(packet, callback, true))
        assertFalse(stream.isClosed)
    }

    @Test
    fun theLanLinkClosesAPayloadThatFails() {
        assertEquals(SendResult.PAYLOAD_FAILED, lanLink().sendPacket(packet, callback, true))
        assertTrue(stream.isClosed)
    }

    @Test
    fun theBluetoothLinkClosesAPayloadThatFails() {
        val link = bluetoothLink(payloadOutput = BrokenOutputStream())

        assertEquals(SendResult.PAYLOAD_FAILED, link.sendPacket(packet, callback, true))
        assertTrue(stream.isClosed)
    }

    @Test
    fun anEmptyPayloadIsClosed() {
        for (link in listOf(lanLink(), bluetoothLink())) {
            val empty = FakeFileStream(ByteArray(0))
            val np = NetworkPacket("file").apply { payload = PacketPayload(empty, 0) }

            assertEquals(SendResult.SENT, link.sendPacket(np, callback, false))
            assertTrue(link.name, empty.isClosed)
        }
    }
}
