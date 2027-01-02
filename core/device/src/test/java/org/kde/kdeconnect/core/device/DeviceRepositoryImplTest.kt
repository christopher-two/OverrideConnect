/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.connection.BaseLink
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import java.util.Date
import org.kde.kdeconnect.core.protocol.DeviceInfo
import org.kde.kdeconnect.core.security.TrustedDevices
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.core.testing.MockSharedPreference

private const val LAPTOP = "laptop"
private const val TABLET = "tablet"
private const val DELETION_WAIT_MS = 1_100L

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceRepositoryImplTest {

    private val preferences = mutableMapOf<String, MockSharedPreference>()
    private val context = MockContext.create {
        every { getSharedPreferences(any(), any()) } answers { preferences.getOrPut(firstArg()) { MockSharedPreference() } }
    }

    private val trustedDevices = TrustedDevices(context)

    private fun link(id: String) = mockk<BaseLink>().also { every { it.deviceId } returns id }

    private fun TestScope.repository(vararg fakes: Pair<String, FakeDevice>) = DeviceRepositoryImpl(
        deviceFactory = FakeDeviceFactory(*fakes),
        trustedDevices = trustedDevices,
        dispatchers = AppDispatchers(io = StandardTestDispatcher(testScheduler)),
    )

    private fun TestScope.changesOf(repository: DeviceRepository): List<List<Device>> {
        val seen = mutableListOf<List<Device>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            repository.observeDevices().toList(seen)
        }
        return seen
    }

    @Test
    fun loadsTheRememberedDevices() = runTest {
        trustedDevices.add(LAPTOP)
        val laptop = FakeDevice(LAPTOP, isPaired = true)
        val repository = repository(LAPTOP to laptop)

        repository.loadRememberedDevices()

        assertSame(laptop.device, repository.getDevice(LAPTOP))
        assertNull(repository.getDevice(TABLET))
        assertNull(repository.getDevice(null))
    }

    @Test
    fun forgetsTheDevicesWhoseCertificateIsNotValid() = runTest {
        val now = System.currentTimeMillis()
        val expired = FakeDevice(LAPTOP, isPaired = true, notAfter = Date(now - 1_000))
        val notEffective = FakeDevice(TABLET, isPaired = true, notBefore = Date(now + 60_000))
        listOf(LAPTOP, TABLET, "without certificate").forEach { trustedDevices.add(it) }
        val repository = repository(LAPTOP to expired, TABLET to notEffective)

        repository.loadRememberedDevices()

        assertEquals(emptyList<Device>(), repository.getDevices())
        assertEquals(emptyList<String>(), trustedDevices.getAll())
    }

    @Test
    fun emitsTheCurrentDevicesAndEachConnection() = runTest {
        val laptop = FakeDevice(LAPTOP)
        val repository = repository(LAPTOP to laptop)
        val seen = changesOf(repository)

        repository.onConnectionReceived(link(LAPTOP))
        repository.onConnectionReceived(link(LAPTOP))

        // The list is the same in the second connection, but it still has to be emitted
        assertEquals(listOf(emptyList(), listOf(laptop.device), listOf(laptop.device)), seen)
        assertEquals(2, laptop.links.size)
    }

    @Test
    fun emitsWhenPairingChanges() = runTest {
        val laptop = FakeDevice(LAPTOP)
        val repository = repository(LAPTOP to laptop)
        repository.onConnectionReceived(link(LAPTOP))
        val seen = changesOf(repository)

        val callback = laptop.pairingCallbacks.single()
        callback.incomingPairRequest()
        callback.pairingFailed("error")
        callback.pairingSuccessful()
        callback.unpaired(laptop.device)

        assertEquals(5, seen.size)
    }

    @Test
    fun emitsOnlyWhenTheDeviceInfoIsDifferent() = runTest {
        val laptop = FakeDevice(LAPTOP)
        val repository = repository(LAPTOP to laptop)
        repository.onConnectionReceived(link(LAPTOP))
        val seen = changesOf(repository)
        val info = mockk<DeviceInfo>().also { every { it.id } returns LAPTOP }

        every { laptop.device.updateDeviceInfo(info) } returns false
        repository.onDeviceInfoUpdated(info)
        assertEquals(1, seen.size)

        every { laptop.device.updateDeviceInfo(info) } returns true
        repository.onDeviceInfoUpdated(info)
        assertEquals(2, seen.size)
    }

    @Test
    fun deletesAnUnpairedDeviceAfterItDisconnects() = runTest {
        val laptop = FakeDevice(LAPTOP)
        val repository = repository(LAPTOP to laptop)
        val link = link(LAPTOP)
        repository.onConnectionReceived(link)
        val seen = changesOf(repository)

        repository.onConnectionLost(link)
        assertSame(laptop.device, repository.getDevice(LAPTOP))

        advanceTimeBy(DELETION_WAIT_MS)
        assertNull(repository.getDevice(LAPTOP))
        assertTrue(laptop.pairingCallbacks.isEmpty())
        assertEquals(emptyList<Device>(), seen.last())
    }

    @Test
    fun keepsAnUnpairedDeviceThatComesBackInTime() = runTest {
        val laptop = FakeDevice(LAPTOP)
        val repository = repository(LAPTOP to laptop)
        val link = link(LAPTOP)
        repository.onConnectionReceived(link)

        repository.onConnectionLost(link)
        repository.onConnectionReceived(link)
        advanceTimeBy(DELETION_WAIT_MS)

        assertSame(laptop.device, repository.getDevice(LAPTOP))
    }

    @Test
    fun keepsAPairedDeviceThatDisconnects() = runTest {
        val laptop = FakeDevice(LAPTOP, isPaired = true)
        val repository = repository(LAPTOP to laptop)
        val link = link(LAPTOP)
        repository.onConnectionReceived(link)

        repository.onConnectionLost(link)
        advanceTimeBy(DELETION_WAIT_MS)

        assertSame(laptop.device, repository.getDevice(LAPTOP))
    }

    @Test
    fun deletesADeviceThatIsUnpairedWhileDisconnected() = runTest {
        trustedDevices.add(LAPTOP)
        val laptop = FakeDevice(LAPTOP, isPaired = true)
        val repository = repository(LAPTOP to laptop)
        repository.loadRememberedDevices()

        laptop.isPaired = false
        laptop.pairingCallbacks.single().unpaired(laptop.device)
        advanceTimeBy(DELETION_WAIT_MS)

        assertNull(repository.getDevice(LAPTOP))
    }

    @Test
    fun reloadsThePluginsOfEveryDevice() = runTest {
        val laptop = FakeDevice(LAPTOP)
        val tablet = FakeDevice(TABLET)
        val repository = repository(LAPTOP to laptop, TABLET to tablet)
        repository.onConnectionReceived(link(LAPTOP))
        repository.onConnectionReceived(link(TABLET))

        repository.reloadAllPlugins()
        runCurrent()

        verify(exactly = 1) { laptop.device.reloadPluginsFromSettings() }
        verify(exactly = 1) { tablet.device.reloadPluginsFromSettings() }
    }
}
