/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.testing.FakeIdentity

class TrustedDevicesTest {

    private lateinit var phone: FakeIdentity
    private lateinit var laptop: FakeIdentity
    private val trustedDevices get() = phone.trustedDevices

    @Before
    fun setup() {
        FakeIdentity.mockBase64()
        phone = FakeIdentity()
        laptop = FakeIdentity()
    }

    @After
    fun cleanup() = unmockkAll()

    @Test
    fun nothingIsKnownOfADeviceThatIsNotPaired() {
        assertFalse(trustedDevices.isTrusted(laptop.id.value))
        assertFalse(trustedDevices.hasCertificate(laptop.id.value))
        assertEquals(0, trustedDevices.getProtocolVersion(laptop.id.value))
        assertThrows(Exception::class.java) { trustedDevices.getCertificate(laptop.id.value) }
        assertThrows(Exception::class.java) { trustedDevices.loadInfo(laptop.id.value) }
    }

    @Test
    fun aPairedDeviceIsRemembered() {
        phone.pairWith(laptop)
        val id = laptop.id.value

        assertEquals(listOf(id), trustedDevices.getAll())
        assertTrue(trustedDevices.isTrusted(id) && trustedDevices.hasCertificate(id))
        assertEquals(
            DeviceInfo(id, laptop.certificate.certificate, "Other", DeviceType.LAPTOP, protocolVersion = 8),
            trustedDevices.loadInfo(id),
        )
    }

    @Test
    fun aDeviceThatIsRemovedLeavesNothing() {
        phone.pairWith(laptop)

        trustedDevices.remove(laptop.id.value)

        assertTrue(trustedDevices.getAll().isEmpty())
        assertFalse(trustedDevices.hasCertificate(laptop.id.value))
    }
}
