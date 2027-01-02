/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.data.repository

import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.protocol.NetworkPacket
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.feature.media.domain.model.LoopMode
import org.kde.kdeconnect.feature.media.domain.model.MediaRemote
import org.kde.kdeconnect.feature.media.domain.model.PlayerCommand
import org.kde.kdeconnect.plugins.mpris.MprisMediaSession
import org.kde.kdeconnect.plugins.mpris.MprisPlugin
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PlayerRepositoryImplTest {

    private val context = MockContext.create {
        every { getString(any()) } answers { firstArg<Int>().toString() }
    }
    private val sent = mutableListOf<NetworkPacket>()
    private val fake = FakeDevice("a", isPaired = true).apply {
        isConnected.value = true
        every { device.sendPacket(any()) } answers { sent += firstArg<NetworkPacket>() }
    }
    private val mediaSession = mockk<MprisMediaSession>(relaxed = true)
    private val repository = PlayerRepositoryImpl(context, FakeDeviceRepository(fake), mediaSession, deviceType = mockk { every { isTv } returns false })

    /** A plugin that knows about one player. */
    private fun plugin(): MprisPlugin = spyk(MprisPlugin(mockk(), mockk(), mockk())).also { plugin ->
        every { plugin.getAlbumArt(any(), any()) } returns null
        plugin.setContext(context, fake.device)
        plugin.onPacketReceived(NetworkPacket("kdeconnect.mpris").apply { this["playerList"] = listOf("vlc") })
    }

    private fun tell(plugin: MprisPlugin, change: NetworkPacket.() -> Unit) {
        plugin.onPacketReceived(NetworkPacket("kdeconnect.mpris").apply { this["player"] = "vlc" }.apply(change))
    }

    @Test
    fun readsWhatThePlayerSays() {
        val plugin = plugin()
        fake.setPlugins(plugin)
        tell(plugin) {
            this["title"] = "Song"
            this["isPlaying"] = true
            this["length"] = 200_000L
            this["pos"] = 1_000L
            this["canSeek"] = true
            this["volume"] = 40
            this["loopStatus"] = "Track"
        }
        val player = repository.getRemote("a")!!.player("vlc")!!
        assertEquals("Song", player.title)
        assertEquals(1_000L, player.position.reportedMs)
        assertEquals(LoopMode.Track, player.loopMode)
        // It never said whether it can shuffle
        assertNull(player.isShuffling)
        assertEquals(40, player.volume)
        assertTrue(player.canSeek)
    }

    @Test
    fun aJumpShowsBeforeTheDeviceAnswers() {
        val plugin = plugin()
        fake.setPlugins(plugin)
        tell(plugin) {
            this["length"] = 200_000L
            this["pos"] = 195_000L
            this["canSeek"] = true
        }
        repository.send("a", "vlc", PlayerCommand.SeekBy(10_000))
        // In microseconds, as the protocol wants it
        assertEquals(10_000_000, sent.last().getInt("Seek"))
        assertEquals(200_000L, repository.getRemote("a")!!.player("vlc")!!.position.reportedMs)
    }

    @Test
    fun followsThePluginWhenItIsTurnedOffAndOn() = runTest {
        val seen = mutableListOf<MediaRemote?>()
        val first = plugin()
        fake.setPlugins(first)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.observeRemote("a").collect { seen += it }
        }
        assertEquals("", seen.last()?.player("vlc")?.title)
        fake.setPlugins()
        assertNull(seen.last())
        val second = plugin()
        fake.setPlugins(second)
        tell(second) { this["title"] = "Song" }
        assertEquals("Song", seen.last()?.player("vlc")?.title)
    }

    @Test
    fun onlyAPlayerThatPlaysIsTakenToTheNotification() {
        val plugin = plugin()
        fake.setPlugins(plugin)
        repository.select("a", "vlc")
        verify(exactly = 0) { mediaSession.playerSelected(any()) }
        tell(plugin) { this["isPlaying"] = true }
        repository.select("a", "vlc")
        verify(exactly = 1) { mediaSession.playerSelected(any()) }
    }

    @Test
    fun goesOnFromTheSameMoment() {
        val plugin = plugin()
        fake.setPlugins(plugin)
        assertNull(repository.getContinueUrl("a", "vlc"))
        tell(plugin) {
            this["url"] = "https://www.youtube.com/watch?v=abc"
            this["length"] = 200_000L
            this["pos"] = 61_000L
        }
        assertEquals("https://www.youtube.com/watch?v=abc&t=61", repository.getContinueUrl("a", "vlc"))
    }
}
