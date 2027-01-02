/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.security

import io.mockk.unmockkAll
import java.security.cert.X509Certificate
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.testing.FakeIdentity

class DeviceCertificateTest {

    private val locale = Locale.getDefault()

    @Before
    fun setup() = FakeIdentity.mockBase64()

    @After
    fun cleanup() {
        Locale.setDefault(locale)
        unmockkAll()
    }

    @Test
    fun theFirstOneIsOfThisDevice() {
        val device = FakeIdentity()
        val certificate = device.certificate.certificate as X509Certificate

        certificate.verify(device.keys.keyPair.public)
        certificate.checkValidity()
        assertEquals(device.id.value, CertificateReader.getCommonName(certificate))
    }

    @Test
    fun itIsTheSameAfterARestart() {
        val device = FakeIdentity()
        device.certificate.initialize()
        device.pairWith(FakeIdentity())

        val restarted = FakeIdentity(device.files)

        assertEquals(device.certificate.certificate, restarted.certificate.certificate)
        assertEquals(device.keys.keyPair.private, restarted.keys.keyPair.private)
        assertEquals(device.id.value, restarted.id.value)
        assertEquals(1, restarted.trustedDevices.getAll().size)
    }

    @Test
    fun anotherOneForgetsThePairedDevices() {
        val device = FakeIdentity()
        device.certificate.initialize()
        device.pairWith(FakeIdentity())
        device.preferences.edit().putString("device_id_preference", "b".repeat(32)).apply()

        val changed = FakeIdentity(device.files)
        changed.certificate.initialize()

        assertNotEquals(device.certificate.certificate, changed.certificate.certificate)
        assertEquals("b".repeat(32), CertificateReader.getCommonName(changed.certificate.certificate as X509Certificate))
        assertTrue(changed.trustedDevices.getAll().isEmpty())
    }

    @Test
    fun oneThatCannotBeReadIsReplaced() {
        val device = FakeIdentity()
        device.preferences.edit().putString("certificate", "AAAA").apply()

        assertEquals(device.id.value, CertificateReader.getCommonName(device.certificate.certificate as X509Certificate))
    }

    @Test
    fun theLanguageOfThePhoneDoesNotMatter() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG-u-nu-arab"))
        val phoneLocale = Locale.getDefault()

        (FakeIdentity().certificate.certificate as X509Certificate).checkValidity()

        assertEquals(phoneLocale, Locale.getDefault())
    }
}
