/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import java.util.Base64
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.security.DeviceCertificate
import org.kde.kdeconnect.core.security.DeviceKeys
import org.kde.kdeconnect.core.security.LocalDeviceId
import org.kde.kdeconnect.core.security.TlsSockets
import org.kde.kdeconnect.core.security.TrustedDevices

/** A device with its own keys, certificate and paired devices. Another one with the same files is it after a restart. */
class FakeIdentity(val files: MutableMap<String, MockSharedPreference> = mutableMapOf()) {

    private val context = mockk<Context> {
        every { getSharedPreferences(any(), any()) } answers { file(firstArg()) }
    }
    val preferences = file("preferences")
    val id = LocalDeviceId(preferences)
    val keys = DeviceKeys(preferences)
    val trustedDevices = TrustedDevices(context)
    val certificate = DeviceCertificate(preferences, keys, id, trustedDevices)
    val sockets = TlsSockets(keys, certificate, trustedDevices)

    private fun file(name: String) = files.getOrPut(name) { MockSharedPreference() }

    fun pairWith(other: FakeIdentity) {
        trustedDevices.saveInfo(
            DeviceInfo(other.id.value, other.certificate.certificate, "Other", DeviceType.LAPTOP, protocolVersion = 8),
        )
        trustedDevices.add(other.id.value)
    }

    companion object {
        /** android.util.Base64 with the one of Java. To undo with unmockkAll(). */
        fun mockBase64() {
            mockkStatic(android.util.Base64::class)
            every { android.util.Base64.encodeToString(any<ByteArray>(), any()) } answers {
                Base64.getMimeEncoder().encodeToString(firstArg())
            }
            every { android.util.Base64.decode(any<String>(), any()) } answers {
                Base64.getMimeDecoder().decode(firstArg<String>())
            }
        }
    }
}
