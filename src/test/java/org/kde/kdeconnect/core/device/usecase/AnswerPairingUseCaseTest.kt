/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.usecase

import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.device.FakeDevice
import org.kde.kdeconnect.core.device.FakeDeviceRepository
import org.kde.kdeconnect.core.device.PairingAnswer

class AnswerPairingUseCaseTest {

    private val fake = FakeDevice("a")
    private val answerPairing = AnswerPairingUseCase(FakeDeviceRepository(fake), testDispatchers())

    @Test
    fun tellsTheDevice() = runTest {
        assertTrue(answerPairing("a", PairingAnswer.Accept))
        verify(exactly = 1) { fake.device.acceptPairing() }
        verify(exactly = 0) { fake.device.cancelPairing() }
        assertTrue(answerPairing("a", PairingAnswer.Reject))
        verify(exactly = 1) { fake.device.cancelPairing() }
    }

    @Test
    fun saysIfTheDeviceIsGone() = runTest {
        assertFalse(answerPairing("b", PairingAnswer.Accept))
    }
}
