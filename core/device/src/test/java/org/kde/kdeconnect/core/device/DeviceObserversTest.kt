/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.testing.FakeDevice

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceObserversTest {

    private val fake = FakeDevice("a")

    @Test
    fun tellsAboutThePluginsUntilNobodyListens() = runTest {
        var changes = 0
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { fake.device.observePluginChanges().collect { changes++ } }
        assertEquals(1, changes)
        fake.notifyPluginsChanged()
        assertEquals(2, changes)
        job.cancelAndJoin()
        assertTrue(fake.pluginsChangedListeners.isEmpty())
    }

    @Test
    fun turnsThePairingCallbacksIntoEvents() = runTest {
        val events = mutableListOf<PairingEvent>()
        val job = launch(UnconfinedTestDispatcher(testScheduler)) { fake.device.observePairingEvents().collect { events += it } }
        fake.pairingCallbacks.single().run {
            incomingPairRequest()
            pairingFailed("Timed out")
            pairingSuccessful()
            unpaired(fake.device)
        }
        assertEquals(
            listOf(
                PairingEvent.RequestedByPeer,
                PairingEvent.Failed("Timed out"),
                PairingEvent.Paired,
                PairingEvent.Unpaired,
            ),
            events,
        )
        job.cancelAndJoin()
        assertTrue(fake.pairingCallbacks.isEmpty())
    }
}
