/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.data.repository

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.plugins.share.PendingUrls
import org.kde.kdeconnect.plugins.share.SharePlugin

class ShareRepositoryImplTest {

    private val fake = FakeDevice("a", isPaired = true)
    private val sharePlugin = mockk<SharePlugin>(relaxed = true) { every { pluginKey } returns "SharePlugin" }
    private val pendingUrls = mockk<PendingUrls>(relaxed = true)
    private val repository = ShareRepositoryImpl(mockk(), FakeDeviceRepository(fake), pendingUrls)
    private val links = SharedContent.Links(listOf("https://kde.org"))

    @Test
    fun sendsToADeviceThatIsThere() {
        fake.isConnected.value = true
        assertEquals(ShareResult.PluginDisabled, repository.share("a", links))
        fake.setPlugins(sharePlugin)
        assertEquals(ShareResult.Sent, repository.share("a", links))
        verify { sharePlugin.sendUrls(links.urls) }
    }

    @Test
    fun keepsTheLinksForADeviceThatIsAway() {
        assertEquals(ShareResult.SavedForLater, repository.share("a", links))
        verify { pendingUrls.add("a", links.urls) }
        assertEquals(ShareResult.NotReachable, repository.share("a", SharedContent.Text("x")))
        assertEquals(ShareResult.UnknownDevice, repository.share("gone", links))
    }
}
