/*
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.lan

import android.net.nsd.NsdManager
import android.net.wifi.WifiManager
import android.os.Looper
import androidx.core.content.getSystemService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.connection.LocalIdentity
import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.core.testing.MockContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@LooperMode(LooperMode.Mode.PAUSED)
class MdnsDiscoveryTest {
    private lateinit var discovery: MdnsDiscovery
    private lateinit var nsd: NsdManager
    private lateinit var lock: WifiManager.MulticastLock
    private val listeners = mutableListOf<NsdManager.DiscoveryListener>()
    private var held = false
    private var isNetworkTrusted = true
    private val networkTrustPolicy = object : NetworkTrustPolicy {
        override fun isAnyNetworkTrusted() = isNetworkTrusted
        override fun observeIsAnyNetworkTrusted() = flowOf(isNetworkTrusted)
        override fun isCurrentNetworkTrusted() = isNetworkTrusted
    }

    @Before
    fun setup() {
        nsd = mockk(relaxed = true) {
            every { discoverServices(any<String>(), any(), any<NsdManager.DiscoveryListener>()) } answers {
                listeners.add(arg(2))
            }
        }
        lock = mockk(relaxed = true) {
            every { acquire() } answers { held = true }
            every { release() } answers { held = false }
            every { isHeld } answers { held }
        }
        val context = MockContext.create {
            every { getSystemService<NsdManager>() } returns nsd
            every { getSystemService<WifiManager>() } returns mockk<WifiManager> {
                every { createMulticastLock(any()) } returns lock
            }
        }
        val localIdentity = mockk<LocalIdentity> { every { id } returns "me" }
        discovery = MdnsDiscovery(context, localIdentity, networkTrustPolicy, AppDispatchers(), { 1716 }, { false }, { _, _ -> })
    }

    @After
    fun cleanup() {
        discovery.stopDiscovering()
    }

    private fun advance(seconds: Long) = shadowOf(Looper.getMainLooper()).idleFor(seconds, TimeUnit.SECONDS)

    @Test
    fun discoveryReleasesLockAfterThirtySecondsAndCanRestart() {
        discovery.startDiscovering()
        advance(29)
        assertTrue(held)
        advance(1)
        assertFalse(held)
        verify(exactly = 1) { nsd.stopServiceDiscovery(listeners[0]) }
        discovery.startDiscovering()
        assertTrue(held)
        advance(30)
        assertFalse(held)
        verify(exactly = 2) { lock.release() }
    }

    @Test
    fun repeatedStartDoesNotExtendActiveWindow() {
        discovery.startDiscovering()
        advance(20)
        discovery.startDiscovering()
        advance(10)
        assertFalse(held)
        assertEquals(1, listeners.size)
    }

    @Test
    fun synchronousStartExceptionReleasesLockAndAllowsRetry() {
        every { nsd.discoverServices(any<String>(), any(), any<NsdManager.DiscoveryListener>()) } throws SecurityException("denied")
        discovery.startDiscovering()
        assertFalse(held)
        advance(30)
        verify(exactly = 0) { nsd.stopServiceDiscovery(any()) }
        every { nsd.discoverServices(any<String>(), any(), any<NsdManager.DiscoveryListener>()) } answers {
            listeners.add(arg(2))
        }
        discovery.startDiscovering()
        assertTrue(held)
    }

    @Test
    fun failedStartCancelsTimeoutWithoutStoppingNextSession() {
        discovery.startDiscovering()
        advance(10)
        listeners[0].onStartDiscoveryFailed("_kdeconnect._udp", 3)
        assertFalse(held)
        discovery.startDiscovering()
        advance(20)
        assertTrue(held)
        advance(10)
        assertFalse(held)
    }

    @Test
    fun oldCallbacksCannotReleaseNewSessionsLock() {
        discovery.startDiscovering()
        val old = listeners[0]
        discovery.stopDiscovering()
        discovery.startDiscovering()
        old.onDiscoveryStopped("_kdeconnect._udp")
        old.onStartDiscoveryFailed("_kdeconnect._udp", 3)
        assertTrue(held)
        advance(30)
        assertFalse(held)
    }

    @Test
    fun unexpectedStopReleasesLockAndCancelsTimeout() {
        discovery.startDiscovering()
        listeners[0].onDiscoveryStopped("_kdeconnect._udp")
        assertFalse(held)
        advance(30)
        verify(exactly = 0) { nsd.stopServiceDiscovery(any()) }
        verify(exactly = 1) { lock.release() }
    }

    @Test
    fun explicitStopIsIdempotentAndCancelsTimeout() {
        discovery.startDiscovering()
        discovery.stopDiscovering()
        discovery.stopDiscovering()
        advance(30)
        assertFalse(held)
        verify(exactly = 1) { lock.release() }
        verify(exactly = 1) { nsd.stopServiceDiscovery(any()) }
    }

    @Test
    fun stopExceptionStillReleasesLock() {
        discovery.startDiscovering()
        every { nsd.stopServiceDiscovery(any()) } throws SecurityException("denied")
        assertThrows(SecurityException::class.java) { discovery.stopDiscovering() }
        assertFalse(held)
        advance(30)
        verify(exactly = 1) { lock.release() }
    }

    @Test
    fun untrustedNetworkDoesNotAcquireLock() {
        isNetworkTrusted = false
        discovery.startDiscovering()
        advance(30)
        verify(exactly = 0) { lock.acquire() }
        assertTrue(listeners.isEmpty())
    }
}
