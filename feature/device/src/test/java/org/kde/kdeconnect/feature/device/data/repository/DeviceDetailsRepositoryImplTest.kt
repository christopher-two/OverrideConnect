/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.data.repository

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.device.PairState
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.core.device.PluginToolId
import org.kde.kdeconnect.core.device.PluginToolTarget
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.FakeSeedColorFinder
import org.kde.kdeconnect.feature.device.domain.model.DeviceDetails
import org.kde.kdeconnect.feature.device.domain.model.RestrictedPlugin
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginUiButton
import org.kde.kdeconnect.core.device.plugin.PluginUiMenuEntry
import org.kde.kdeconnect.plugins.mpris.MprisPlayer
import org.kde.kdeconnect.plugins.mpris.MprisPlugin

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceDetailsRepositoryImplTest {

    private val fake = FakeDevice("a", isPaired = true).apply {
        isConnected.value = true
        every { device.isPluginEnabled(any()) } answers { firstArg<String>() != PluginKeys.SMS }
    }
    private val devices = FakeDeviceRepository(fake)
    private val repository = DeviceDetailsRepositoryImpl(devices, FakeSeedColorFinder(), deviceCertificate = mockk())
    private val states = mutableListOf<DeviceDetails?>()

    private fun TestScope.collectStates() = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        repository.observeDevice("a").collect { states += it }
    }

    private fun plugin(key: String): Plugin = mockk {
        every { pluginKey } returns key
        every { displayName } returns key
        every { getUiButtons() } returns listOf(PluginUiButton("button", PluginToolTarget.Action {}))
        every { getUiMenuEntries() } returns listOf(PluginUiMenuEntry("entry", PluginToolTarget.Action {}))
    }

    @Test
    fun anUnknownDeviceIsNull() = runTest {
        assertNull(repository.observeDevice("b").first())
    }

    @Test
    fun followsEveryChange() = runTest {
        collectStates()
        fake.name.value = "Renamed"
        assertEquals("Renamed", states.last()?.name)
        fake.pairState.value = PairState.Requested
        assertEquals(PairState.Requested, states.last()?.pairState)
        fake.isConnected.value = false
        assertFalse(states.last()!!.isReachable)
    }

    @Test
    fun followsADeviceThatIsForgottenAndFoundAgain() = runTest {
        val events = mutableListOf<PairingEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.observePairingEvents("a").collect { events += it }
        }
        collectStates()

        // What happens when one that isn't paired is out of reach for a while
        fake.isConnected.value = false
        devices.setDevices()
        assertFalse(states.last()!!.isReachable)

        val found = FakeDevice("a").apply { isConnected.value = true }
        devices.setDevices(found)
        assertTrue(states.last()!!.isReachable)
        assertEquals(PairState.NotPaired, states.last()?.pairState)

        found.pairingCallbacks.forEach { it.incomingPairRequest() }
        assertEquals(listOf<PairingEvent>(PairingEvent.RequestedByPeer), events)
        assertEquals(emptyList<Any>(), fake.pairingCallbacks + fake.pluginsChangedListeners)
        assertFalse(null in states)
    }

    @Test
    fun offersWhatThePluginsOfferOnlyWhileConnected() = runTest {
        collectStates()
        fake.setPlugins(plugin(PluginKeys.SHARE))
        assertEquals(listOf(PluginToolId.ofButton(PluginKeys.SHARE, 0)), states.last()?.tools?.map { it.id })
        assertEquals(listOf(PluginToolId.ofMenuEntry(PluginKeys.SHARE, 0)), states.last()?.quickActions?.map { it.id })
        fake.isConnected.value = false
        assertEquals(emptyList<Any>(), states.last()!!.tools + states.last()!!.quickActions)
    }

    @Test
    fun tellsOnlyAboutTheEnabledPluginsThatNeedPermissions() = runTest {
        every { fake.device.pluginsWithoutPermissions } returns ConcurrentHashMap(
            listOf(PluginKeys.SMS, PluginKeys.CONTACTS).associateWith(::plugin)
        )
        every { fake.device.pluginsWithoutOptionalPermissions } returns ConcurrentHashMap(
            mapOf(PluginKeys.TELEPHONY to plugin(PluginKeys.TELEPHONY))
        )
        collectStates()
        assertEquals(
            listOf(
                RestrictedPlugin(PluginKeys.CONTACTS, PluginKeys.CONTACTS, isOptional = false),
                RestrictedPlugin(PluginKeys.TELEPHONY, PluginKeys.TELEPHONY, isOptional = true),
            ),
            states.last()?.restrictedPlugins,
        )
    }

    @Test
    fun followsThePlayers() = runTest {
        val handlers = mutableListOf<() -> Unit>()
        val player = mockk<MprisPlayer>(relaxed = true) {
            every { playerName } returns "vlc"
            every { title } returns "First"
            every { isPlaying } returns true
            every { isPauseAllowed } returns true
            every { getAlbumArt() } returns null
        }
        val mpris = mockk<MprisPlugin>(relaxed = true) {
            every { pluginKey } returns PluginKeys.MPRIS
            every { playingPlayer } returns player
            every { setPlayerStatusUpdatedHandler(any(), any()) } answers { handlers += secondArg<() -> Unit>() }
        }
        collectStates()
        fake.setPlugins(mpris)
        assertEquals("First", states.last()?.nowPlaying?.title)
        assertTrue(states.last()!!.nowPlaying!!.canPlayPause)

        every { player.title } returns "Second"
        handlers.forEach { it() }
        assertEquals("Second", states.last()?.nowPlaying?.title)

        // A player with nothing to play isn't shown
        every { player.title } returns ""
        handlers.forEach { it() }
        assertNull(states.last()?.nowPlaying)

        fake.setPlugins()
        verify(exactly = 1) { mpris.removePlayerStatusUpdatedHandler(any()) }
    }
}
