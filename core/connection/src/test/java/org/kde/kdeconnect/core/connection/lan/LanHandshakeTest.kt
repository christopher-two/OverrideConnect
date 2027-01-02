/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.io.ByteArrayOutputStream
import java.security.cert.Certificate
import javax.net.ssl.HandshakeCompletedListener
import javax.net.ssl.SSLSocket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.security.TlsSockets

class LanHandshakeTest {

    private val certificate = mockk<Certificate>()
    private val localIdentity = mockk<LocalIdentity> {
        every { info } returns DeviceInfo(
            "5".repeat(32), certificate, "Us", DeviceType.PHONE, DeviceInfo.PROTOCOL_VERSION, emptySet(), emptySet(),
        )
    }
    private var currentNumber = 0L
    private var securedNumber = -1L

    /** Does a handshake with a peer that sends [change]d identity, and returns the one that it was sent. */
    private fun handshake(protocolVersion: Int = 8, change: NetworkPacket.() -> Unit): NetworkPacket? {
        val peer = DeviceInfo(
            "z".repeat(32), certificate, "Peer", DeviceType.DESKTOP, protocolVersion, emptySet(), emptySet(),
        ).toIdentityPacket().apply(change)
        val sent = ByteArrayOutputStream()
        val listener = slot<HandshakeCompletedListener>()
        val socket = mockk<SSLSocket>(relaxed = true) {
            every { addHandshakeCompletedListener(capture(listener)) } returns Unit
            every { outputStream } returns sent
            every { inputStream } returns peer.serialize().byteInputStream()
        }
        val tlsSockets = mockk<TlsSockets> { every { convertToSslSocket(any(), any(), any(), any()) } returns socket }
        val handshake = LanHandshake(
            localIdentity, tlsSockets, CoroutineScope(Dispatchers.Unconfined), { currentNumber },
        ) { _, number, _ -> securedNumber = number }

        handshake.start(ReceivedIdentity(peer, isDeviceTrusted = false), mockk(), clientMode = false)
        listener.captured.handshakeCompleted(
            mockk(relaxed = true) { every { peerCertificates } returns arrayOf(certificate) },
        )
        return if (sent.size() == 0) null else NetworkPacket.unserialize(sent.toString("UTF-8"))
    }

    private fun NetworkPacket.connectionNumber() = getLong("connectionNumber", 0)

    @Test
    fun theHighestOfTheNumbersOfBothEndsIsTheOneOfTheConnection() {
        val high = 1L shl 40 // Doesn't fit in 32 bits

        val sent = handshake { set("connectionNumber", high) }!!

        assertTrue(sent.connectionNumber() in 1..ConnectionNumbers.MAX_STEP)
        assertEquals(high, securedNumber)
    }

    @Test
    fun theNumberSentIsHigherThanTheOneOfTheConnectionInUse() {
        currentNumber = 1000

        val sent = handshake { set("connectionNumber", 1) }!!

        assertTrue(sent.connectionNumber() > 1000)
        assertEquals(sent.connectionNumber(), securedNumber)
    }

    @Test
    fun aConnectionWithoutAValidNumberHasNone() {
        val changes = listOf<NetworkPacket.() -> Unit>(
            {},
            { set("connectionNumber", 0) },
            { set("connectionNumber", -1) },
            { set("connectionNumber", ConnectionNumbers.MAX + 1) },
            { set("connectionNumber", 1e300) },
            { set("connectionNumber", "a") },
            { set("connectionNumber", true) },
        )
        for (change in changes) {
            securedNumber = -1
            handshake(change = change)
            assertEquals(0, securedNumber)
        }
    }

    @Test
    fun anOlderProtocolExchangesNoNumbers() {
        val sent = handshake(protocolVersion = 7) { set("connectionNumber", 5) }

        assertEquals(null, sent)
        assertEquals(0, securedNumber)
    }

    /** The peer can't force us to keep a connection by sending the highest possible number. */
    @Test
    fun noNumberIsSentAfterTheHighestOne() {
        currentNumber = ConnectionNumbers.MAX

        val sent = handshake { set("connectionNumber", 1) }!!

        assertTrue(!sent.has("connectionNumber"))
        assertEquals(0, securedNumber)
    }
}
