/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceLinksTest {

    private val provider = mockk<BaseLinkProvider>(relaxed = true)
    private val receiver = mockk<ConnectionReceiver>()
    private val links = DeviceLinks(listOf(provider), receiver)

    @Test
    fun theReceiverIsToldOnceEvenIfItStartsAgain() {
        links.start()
        links.stop()
        links.start()

        verify(exactly = 1) { provider.addConnectionReceiver(receiver) }
        verify(exactly = 2) { provider.onStart() }
    }

    @Test
    fun startingTwiceIsTheSameAsOnce() {
        links.start()
        links.start()

        assertTrue(links.isStarted)
        verify(exactly = 1) { provider.onStart() }
    }

    @Test
    fun onlyRefreshesWhileItIsStarted() {
        links.refresh()
        verify(exactly = 0) { provider.onNetworkChange(any()) }

        links.start()
        links.refresh()
        verify(exactly = 1) { provider.onNetworkChange(null) }

        links.stop()
        links.refresh()
        assertFalse(links.isStarted)
        verify(exactly = 1) { provider.onNetworkChange(any()) }
    }
}
