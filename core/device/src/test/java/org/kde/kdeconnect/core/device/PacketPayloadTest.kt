/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.security.cert.Certificate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.connection.SendResult
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.protocol.PacketPayload
import org.kde.kdeconnect.core.protocol.SendPacketStatusCallback

/** What a device does with a packet and its payload, depending on what its links make of it. */
class PacketPayloadTest {

    private val info = DeviceInfo("a", mockk<Certificate>(), "Test", DeviceType.PHONE, 8, null, null)
    private val factory = DeviceFactoryImpl(
        context = mockk(relaxed = true),
        dispatchers = AppDispatchers(),
        pairingNotifier = mockk(relaxed = true),
        trustedDevices = mockk(relaxed = true),
        deviceStats = mockk(relaxed = true),
        pluginFactory = mockk(relaxed = true),
        deviceCertificate = mockk(),
    )
    private val payload = mockk<PacketPayload>(relaxed = true) { every { payloadSize } returns 10 }
    private val packet = NetworkPacket(NetworkPacket.PACKET_TYPE_PAIR).also { it.payload = payload }
    private val callback = mockk<SendPacketStatusCallback>(relaxed = true)

    private fun link(result: SendResult, linkPriority: Int) = mockk<BaseLink>(relaxed = true) {
        every { deviceInfo } returns info
        every { linkProvider.priority } returns linkPriority
        every { sendPacket(any(), any(), any()) } returns result
    }

    @Test
    fun anotherLinkSendsWhatTheFirstOneCouldNot() {
        val device = factory.createDiscovered(link(SendResult.NOT_SENT, 20))
        val second = link(SendResult.SENT, 10)
        device.addLink(second)

        assertTrue(device.sendPacketBlocking(packet, callback))
        verify(exactly = 1) { second.sendPacket(packet, callback, false) }
        verify(exactly = 0) { payload.close() } // The link that sent it closes it
    }

    @Test
    fun aPacketIsNotSentAgainIfOnlyItsPayloadFailed() {
        val device = factory.createDiscovered(link(SendResult.PAYLOAD_FAILED, 20))
        val second = link(SendResult.SENT, 10)
        device.addLink(second)

        assertFalse(device.sendPacketBlocking(packet, callback))
        verify(exactly = 0) { second.sendPacket(any(), any(), any()) }
    }

    @Test
    fun thePayloadIsClosedIfNoLinkCanSendIt() {
        val device = factory.createDiscovered(link(SendResult.NOT_SENT, 20))

        assertFalse(device.sendPacketBlocking(packet, callback))
        verify { payload.close() }
    }

    @Test
    fun thePayloadIsClosedIfTheDeviceIsDisconnected() {
        val link = link(SendResult.SENT, 20)
        val device = factory.createDiscovered(link)
        device.removeLink(link)

        device.sendPacket(packet, callback)

        verify { payload.close() }
        verify { callback.onFailure(any()) }
    }
}
