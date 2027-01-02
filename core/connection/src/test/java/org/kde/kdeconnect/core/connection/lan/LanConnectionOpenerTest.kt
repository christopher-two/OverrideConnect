/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import java.net.DatagramPacket
import java.net.InetAddress
import java.net.Socket
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TestTimeSource
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.connection.DeviceHost
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.security.TrustedDevices
import org.kde.kdeconnect.core.testing.SocketPair

class LanConnectionOpenerTest {

    private val time = TestTimeSource()
    private val networkTrustPolicy = mockk<NetworkTrustPolicy> { every { isCurrentNetworkTrusted() } returns true }
    private val handshake = mockk<LanHandshake> { justRun { start(any(), any(), any()) } }
    private val me = "me".padEnd(32, '0')
    private val peer = "peer".padEnd(32, '0')
    private val localIdentity = mockk<LocalIdentity> { every { id } returns me }
    private val trustedDevices = mockk<TrustedDevices> {
        every { isTrusted(any()) } returns false
        every { hasCertificate(any()) } returns true
        every { getProtocolVersion(any()) } returns 8
    }
    private val identityReader = IdentityReader(localIdentity, trustedDevices, networkTrustPolicy)
    private var deviceCount = 0
    private val customDeviceAddresses = CustomDeviceAddresses()
    private val opener = LanConnectionOpener(
        localIdentity,
        trustedDevices,
        identityReader,
        customDeviceAddresses,
        handshake,
        ConnectionRateLimiter(time),
        ConnectionRateLimiter(time),
        ConnectionRateLimiter(time),
        { deviceCount },
    )
    private lateinit var sockets: SocketPair

    @Before
    fun setup() {
        sockets = SocketPair()
    }

    @After
    fun cleanup() = sockets.close()

    private fun identity(change: NetworkPacket.() -> Unit = {}) =
        NetworkPacket(NetworkPacket.PACKET_TYPE_IDENTITY).apply {
            set("deviceId", peer)
            set("deviceName", "Peer")
            set("protocolVersion", 8)
            change()
        }

    private fun accept(packet: NetworkPacket, socket: Socket = sockets.near) {
        sockets.far.getOutputStream().write(packet.serialize().toByteArray())
        opener.onSocketAccepted(socket)
    }

    private fun assertRefused() {
        assertTrue(sockets.near.isClosed)
        verify(exactly = 0) { handshake.start(any(), any(), any()) }
    }

    @Test
    fun whoeverConnectsIsSecuredFromThisSide() {
        accept(identity())

        verify { handshake.start(match { it.deviceId == peer && !it.isDeviceTrusted }, sockets.near, true) }
        assertFalse(sockets.near.isClosed)
    }

    @Test
    fun aConnectionForAnotherDeviceIsRefused() {
        accept(identity { set("targetDeviceId", "other") })
        assertRefused()
    }

    @Test
    fun aConnectionForAnotherVersionIsRefused() {
        accept(identity { set("targetProtocolVersion", 7) })
        assertRefused()
    }

    @Test
    fun aTrustedDeviceCannotGoBackToAnOlderVersion() {
        every { trustedDevices.isTrusted(any()) } returns true
        accept(identity { set("protocolVersion", 7) })
        assertRefused()
    }

    @Test
    fun aTrustedDeviceConnectsEvenIfThereAreMany() {
        every { trustedDevices.isTrusted(any()) } returns true
        deviceCount = 42
        accept(identity())
        verify { handshake.start(any(), any(), any()) }
    }

    @Test
    fun anUnknownDeviceIsRefusedIfThereAreTooMany() {
        deviceCount = 42
        accept(identity())
        assertRefused()
    }

    @Test
    fun anAddressOutsideOfTheLocalNetworkIsRefusedUnlessTheUserAddedIt() {
        val outsider = mockk<Socket>(relaxed = true) {
            every { inetAddress } returns InetAddress.getByName("8.8.8.8")
            every { getInputStream() } returns identity().serialize().byteInputStream()
        }
        opener.onSocketAccepted(outsider)
        verify { outsider.close() }

        time += 2.seconds
        customDeviceAddresses.update(listOfNotNull(DeviceHost.parse("8.8.8.8")))
        opener.onSocketAccepted(outsider)
        verify(exactly = 1) { handshake.start(any(), outsider, true) }
    }

    private fun connectFrom(address: String, change: NetworkPacket.() -> Unit = {}) {
        val socket = mockk<Socket>(relaxed = true) {
            every { inetAddress } returns InetAddress.getByName(address)
            every { getInputStream() } returns identity(change).serialize().byteInputStream()
        }
        opener.onSocketAccepted(socket)
    }

    /** With an invalid port, so that it isn't connected to. */
    private fun announceFrom(address: String) {
        val data = identity { set("tcpPort", 1) }.serialize().toByteArray()
        opener.onAnnouncementReceived(DatagramPacket(data, data.size, InetAddress.getByName(address), 1716))
    }

    private fun assertHandshakes(count: Int) = verify(exactly = count) { handshake.start(any(), any(), any()) }

    private val withTieBreak: NetworkPacket.() -> Unit = { set("supportsTieBreak", true) }

    @Test
    fun theSameDeviceCanConnectTwiceAtOnceIfItBreaksTies() {
        connectFrom("192.168.0.2", withTieBreak)
        connectFrom("192.168.0.3", withTieBreak)
        assertHandshakes(2)
    }

    @Test
    fun theSameDeviceHasToWaitIfItDoesNotBreakTies() {
        connectFrom("192.168.0.2")
        connectFrom("192.168.0.3")
        assertHandshakes(1)
    }

    @Test
    fun theSameAddressHasToWaitEvenIfItBreaksTies() {
        connectFrom("192.168.0.2", withTieBreak)
        connectFrom("192.168.0.2", withTieBreak)
        assertHandshakes(1)
    }

    @Test
    fun aConnectionAfterTheAnnouncementIsAcceptedIfItBreaksTies() {
        announceFrom("192.168.0.2")
        connectFrom("192.168.0.2", withTieBreak)
        assertHandshakes(1)
    }

    @Test
    fun aConnectionAfterTheAnnouncementIsRefusedIfItDoesNotBreakTies() {
        announceFrom("192.168.0.2")
        connectFrom("192.168.0.2")
        assertHandshakes(0)
    }

    /** A device with two addresses can connect from one of them and announce itself from the other. */
    @Test
    fun anAnnouncementAfterAConnectionOfTheSameDeviceIsIgnored() {
        connectFrom("192.168.0.2", withTieBreak)
        time += 600.milliseconds
        announceFrom("192.168.0.3")
        time += 600.milliseconds
        // Had the announcement counted, this one would have to wait
        connectFrom("192.168.0.4")
        assertHandshakes(2)
    }

    @Test
    fun theIdentityHasToBeOfAnotherDeviceAndValid() {
        assertNull(identityReader.read("not json"))
        assertNull(identityReader.read(identity { set("deviceId", "short") }.serialize()))
        assertNull(identityReader.read(identity { set("deviceId", me) }.serialize()))
        assertNull(identityReader.read(NetworkPacket("kdeconnect.ping").serialize()))
    }

    @Test
    fun onlyKnownDevicesAreWelcomeInANetworkThatIsNotTrusted() {
        every { networkTrustPolicy.isCurrentNetworkTrusted() } returns false
        assertNull(identityReader.read(identity().serialize()))

        time += 2.seconds
        every { trustedDevices.isTrusted(any()) } returns true
        assertTrue(identityReader.read(identity().serialize())!!.isDeviceTrusted)
    }
}
