/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import android.bluetooth.BluetoothSocket
import io.mockk.every
import io.mockk.mockk
import java.io.DataInputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.Socket
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.testing.SocketPair

class ConnectionMultiplexerTest {

    private lateinit var sockets: SocketPair
    private val executor = Executors.newCachedThreadPool()

    @Before
    fun setup() {
        sockets = SocketPair()
    }

    @After
    fun cleanup() {
        sockets.close()
        executor.shutdownNow()
    }

    private fun multiplexer(socket: Socket) = ConnectionMultiplexer(
        mockk<BluetoothSocket> {
            every { inputStream } returns socket.getInputStream()
            every { outputStream } returns socket.getOutputStream()
            every { isConnected } answers { !socket.isClosed }
            every { close() } answers { socket.close() }
        },
        AppDispatchers(),
    )

    private fun <T> inBackground(block: () -> T) = executor.submit(Callable { block() })

    @Test
    fun theDefaultChannelGoesBothWays() {
        val near = multiplexer(sockets.near)
        val far = multiplexer(sockets.far)
        val answer = inBackground {
            val received = ByteArray(5).also { DataInputStream(far.defaultInputStream).readFully(it) }
            far.defaultOutputStream.write(received.reversedArray())
            received
        }
        near.defaultOutputStream.write("hello".toByteArray())
        val reply = inBackground { ByteArray(5).also { DataInputStream(near.defaultInputStream).readFully(it) } }

        assertEquals("hello", String(answer.get(10, TimeUnit.SECONDS)))
        assertEquals("olleh", String(reply.get(10, TimeUnit.SECONDS)))
    }

    @Test
    fun aPayloadLargerThanTheBufferArrivesWholeAndEnds() {
        val near = multiplexer(sockets.near)
        val far = multiplexer(sockets.far)
        val payload = ByteArray(300_000) { (it * 31).toByte() }

        val id = near.newChannel()
        near.defaultOutputStream // The other end knows the channel once it has read what comes before this
        val sent = inBackground { near.getChannelOutputStream(id).use { it.write(payload) } }
        val received = inBackground {
            val input = waitFor { far.getChannelInputStream(id) }
            input.readBytes()
        }

        assertArrayEquals(payload, received.get(30, TimeUnit.SECONDS))
        sent.get(10, TimeUnit.SECONDS)
    }

    /** One direction of a socket. As in a real one, writing blocks while the other end doesn't read. */
    private class Pipe {
        private val monitor = Object()
        private val buffer = ArrayDeque<Byte>()
        private var isClosed = false

        fun close() = synchronized(monitor) {
            isClosed = true
            monitor.notifyAll()
        }

        val input = object : InputStream() {
            override fun read(): Int {
                val b = ByteArray(1)
                return if (read(b, 0, 1) == -1) -1 else b[0].toInt() and 0xff
            }

            override fun read(b: ByteArray, off: Int, len: Int): Int = synchronized(monitor) {
                while (buffer.isEmpty() && !isClosed) monitor.wait()
                if (isClosed) throw IOException("Closed")
                val amount = minOf(len, buffer.size)
                for (i in 0 until amount) b[off + i] = buffer.removeFirst()
                monitor.notifyAll()
                amount
            }
        }

        val output = object : OutputStream() {
            override fun write(b: Int) = write(byteArrayOf(b.toByte()), 0, 1)

            override fun write(b: ByteArray, off: Int, len: Int): Unit = synchronized(monitor) {
                for (i in off until off + len) {
                    while (buffer.size >= PIPE_CAPACITY && !isClosed) monitor.wait()
                    if (isClosed) throw IOException("Closed")
                    buffer.addLast(b[i])
                    monitor.notifyAll()
                }
            }
        }
    }

    private fun multiplexer(incoming: Pipe, outgoing: Pipe) = ConnectionMultiplexer(
        mockk<BluetoothSocket> {
            every { inputStream } returns incoming.input
            every { outputStream } returns outgoing.output
            every { isConnected } returns true
            every { close() } answers {
                incoming.close()
                outgoing.close()
            }
        },
        AppDispatchers(),
    )

    @Test
    fun payloadsGoBothWaysAtOnce() {
        val nearToFar = Pipe()
        val farToNear = Pipe()
        val near = multiplexer(farToNear, nearToFar)
        val far = multiplexer(nearToFar, farToNear)
        fun send(from: ConnectionMultiplexer, id: UUID, data: ByteArray) = inBackground {
            from.getChannelOutputStream(id).use { output ->
                for (offset in data.indices step 1024) {
                    output.write(data, offset, minOf(1024, data.size - offset))
                }
            }
        }
        fun receive(to: ConnectionMultiplexer, id: UUID) = inBackground {
            waitFor { to.getChannelInputStream(id) }.readBytes()
        }
        val fromNear = Random(1).nextBytes(500_000)
        val fromFar = Random(2).nextBytes(500_000)

        try {
            val nearId = near.newChannel()
            val farId = far.newChannel()
            val receivedByFar = receive(far, nearId)
            val receivedByNear = receive(near, farId)
            send(near, nearId, fromNear)
            send(far, farId, fromFar)

            assertArrayEquals(fromNear, receivedByFar.get(20, TimeUnit.SECONDS))
            assertArrayEquals(fromFar, receivedByNear.get(20, TimeUnit.SECONDS))
        } finally {
            nearToFar.close()
            farToNear.close()
        }
    }

    @Test
    fun whoWaitsIsReleasedWhenTheConnectionCloses() {
        val near = multiplexer(sockets.near)
        val far = multiplexer(sockets.far)
        val read = inBackground { far.defaultInputStream.read() }

        near.close()

        assertEquals(-1, read.get(10, TimeUnit.SECONDS))
        assertThrows(IOException::class.java) { near.getChannelInputStream(UUID.randomUUID()) }
        assertThrows(IOException::class.java) { near.defaultOutputStream }
    }

    @Test
    fun startsByTellingTheVersionOfTheProtocol() {
        multiplexer(sockets.near)

        val hello = ByteArray(23).also { DataInputStream(sockets.far.getInputStream()).readFully(it) }

        // Type 0, 4 bytes of content, no channel, and version 1 as both the oldest and the newest
        assertArrayEquals(byteArrayOf(0, 0, 4) + ByteArray(16) + byteArrayOf(0, 1, 0, 1), hello)
    }

    @Test
    fun aPeerThatDoesNotTellItsVersionIsDropped() {
        val near = multiplexer(sockets.near)
        val stream = near.defaultInputStream
        val read = inBackground {
            try {
                stream.read()
            } catch (_: IOException) {
                -1 // It was dropped before this started to read
            }
        }

        sockets.far.getOutputStream().write(byteArrayOf(1) + ByteArray(18))

        assertEquals(-1, read.get(10, TimeUnit.SECONDS))
    }

    private companion object {
        const val PIPE_CAPACITY = 2048
    }

    private fun <T> waitFor(block: () -> T): T {
        repeat(200) {
            try {
                return block()
            } catch (_: IOException) {
                Thread.sleep(25)
            }
        }
        return block()
    }
}
