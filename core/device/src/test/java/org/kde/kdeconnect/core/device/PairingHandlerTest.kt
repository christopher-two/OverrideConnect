/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.Base64
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.security.CertificateReader
import org.kde.kdeconnect.core.security.DeviceCertificate

@OptIn(ExperimentalCoroutinesApi::class)
class PairingHandlerTest {
    private val certA = CertificateReader.parse(Base64.getMimeDecoder().decode(
        "MIIBkzCCATmgAwIBAgIBATAKBggqhkjOPQQDBDBTMS0wKwYDVQQDDCRlZTA2MWE3NV9lNDAzXzRlY2NfOTI2" +
            "MV81ZmZlMjcyMmY2OTgxFDASBgNVBAsMC0tERSBDb25uZWN0MQwwCgYDVQQKDANLREUwHhcNMjMwOTE1MjIw" +
            "MDAwWhcNMzQwOTE1MjIwMDAwWjBTMS0wKwYDVQQDDCRlZTA2MWE3NV9lNDAzXzRlY2NfOTI2MV81ZmZlMjcy" +
            "MmY2OTgxFDASBgNVBAsMC0tERSBDb25uZWN0MQwwCgYDVQQKDANLREUwWTATBgcqhkjOPQIBBggqhkjOPQMB" +
            "BwNCAASqOIKTm5j6x8DKgYSkItLmjCgIXP0gkOW6bmVvloDGsYnvqYLMFGe7YW8g8lT/qPBTEfDOM4UpQ8X6" +
            "jidE+XrnMAoGCCqGSM49BAMEA0gAMEUCIEpk6VNpbt3tfbWDf0TmoJftRq3wAs3Dke7d5vMZlivyAiEA/ZXt" +
            "SRqPjs/2RN9SynKhSUA9/z0PNq6LYoAaC6TdomM="
    ))
    private val certB = CertificateReader.parse(Base64.getMimeDecoder().decode(
        "MIIBkzCCATmgAwIBAgIBATAKBggqhkjOPQQDBDBTMS0wKwYDVQQDDCQxNTdiYmMyOF82ZjJiXzRiMTZfYmQw" +
            "Ml8xMzM0NWMwMjU0M2MxFDASBgNVBAsMC0tERSBDb25uZWN0MQwwCgYDVQQKDANLREUwHhcNMjQwMTE3MjMw" +
            "MDAwWhcNMzUwMTE3MjMwMDAwWjBTMS0wKwYDVQQDDCQxNTdiYmMyOF82ZjJiXzRiMTZfYmQwMl8xMzM0NWMw" +
            "MjU0M2MxFDASBgNVBAsMC0tERSBDb25uZWN0MQwwCgYDVQQKDANLREUwWTATBgcqhkjOPQIBBggqhkjOPQMB" +
            "BwNCAAQ5W53rrDJps9v/sszQf0eLtvoGiRbfsY+snO6IJJfi1pFeHDQj2nAE+aTyUYelrcx1eIuqxFHnJTFt" +
            "/HqXwuAvMAoGCCqGSM49BAMEA0gAMEUCIBIk3zKPz/M0c82nvCGFDXGGmfdojHsx3G5DbYNNKqFVAiEAzhBG" +
            "e960/4NDiaVcOplBaeg5xNJKs3Kq+22J6JOii4Y="))

    private val deviceCertificate = mockk<DeviceCertificate> { every { certificate } returns certA }

    @Test
    fun getVerificationKey() {
        val timestampA = 1737228658L
        val timestampB = 2737228658L
        Assert.assertEquals("54DC916E", PairingVerificationKey.create(certA, certB, timestampA))
        Assert.assertEquals("54DC916E", PairingVerificationKey.create(certB, certA, timestampA))
        Assert.assertEquals("8C07153A", PairingVerificationKey.create(certA, certB, timestampB))
    }


    @Test
    fun theCodeIsReadyWhenTheRequestIsSeen() = runTest {
        val device = mockk<Device>(relaxed = true) {
            every { isReachable } returns true
            every { protocolVersion } returns 8
            every { certificate } returns certB
        }
        val handler = PairingHandler(device, mockk(relaxed = true), PairState.NotPaired, AppDispatchers(), deviceCertificate)
        val codes = mutableListOf<String?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            handler.stateFlow.collect { if (it == PairState.Requested) codes += handler.verificationKey() }
        }
        handler.requestPairing()
        Assert.assertEquals(listOf(handler.verificationKey()), codes)
        handler.cancelPairing()
    }

    @Test
    fun acceptPairingRequiresIncomingRequest() {
        val device = mockk<Device>(relaxed = true)
        val handler = PairingHandler(device, mockk(relaxed = true), PairState.NotPaired, AppDispatchers(), deviceCertificate)

        handler.acceptPairing()

        Assert.assertEquals(PairState.NotPaired, handler.state)
        verify(exactly = 0) { device.sendPacket(any(), any()) }
    }

    @Test
    fun cancelPairingRequiresPairingInProgress() {
        val device = mockk<Device>(relaxed = true)
        val callback = mockk<PairingCallback>(relaxed = true)
        val handler = PairingHandler(device, callback, PairState.Paired, AppDispatchers(), deviceCertificate)

        handler.cancelPairing()

        Assert.assertEquals(PairState.Paired, handler.state)
        verify(exactly = 0) { device.sendPacket(any()) }
        verify(exactly = 0) { callback.pairingFailed(any()) }
    }

    @Test
    fun getVerificationKeyV7() {
        Assert.assertEquals("F3900DB5", PairingVerificationKey.createV7(certA, certB))
        Assert.assertEquals("F3900DB5", PairingVerificationKey.createV7(certB, certA))
        Assert.assertEquals("97A75917", PairingVerificationKey.createV7(certA, certA))
    }
}
