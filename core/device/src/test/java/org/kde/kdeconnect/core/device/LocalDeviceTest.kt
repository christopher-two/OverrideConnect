/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.security.LocalDeviceId
import org.kde.kdeconnect.core.testing.FakeIdentity
import org.kde.kdeconnect.core.testing.MockSharedPreference

class LocalDeviceTest {

    @Before
    fun setup() = FakeIdentity.mockBase64()

    @After
    fun cleanup() = unmockkAll()

    @Test
    fun theOthersGetItsNameTypeAndPlugins() {
        val phone = FakeIdentity()
        val device = LocalDevice(
            preferences = phone.preferences,
            deviceId = phone.id,
            deviceType = mockk { every { type } returns DeviceType.TABLET },
            deviceCertificate = phone.certificate,
            pluginFactory = mockk {
                every { incomingCapabilities } returns setOf("in")
                every { outgoingCapabilities } returns setOf("out")
            },
        )
        device.rename("My <tablet>")

        val expected = DeviceInfo(
            id = phone.id.value,
            certificate = phone.certificate.certificate,
            name = "My tablet",
            type = DeviceType.TABLET,
            protocolVersion = 8,
            incomingCapabilities = setOf("in"),
            outgoingCapabilities = setOf("out"),
        )
        assertEquals(expected, device.info)
    }

    @Test
    fun anIdThatIsNotValidIsReplaced() {
        val preferences = MockSharedPreference()
        preferences.edit().putString("device_id_preference", "short").apply()

        val id = LocalDeviceId(preferences).value

        assertNotEquals("short", id)
        assertTrue(DeviceInfo.isValidDeviceId(id))
        assertEquals(id, LocalDeviceId(preferences).value)
    }
}
