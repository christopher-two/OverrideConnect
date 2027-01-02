/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.presentation

import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.app.domain.usecase.GetLaunchTargetUseCase
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.PairingAnswer
import org.kde.kdeconnect.core.device.usecase.AnswerPairingUseCase
import org.kde.kdeconnect.core.device.usecase.GetLastDeviceUseCase
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.core.device.usecase.SetLastDeviceUseCase
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceConnections
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.FakeLastDeviceRepository
import org.kde.kdeconnect.core.testing.FakeLocalDeviceRepository
import org.kde.kdeconnect.core.testing.testDispatchers
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ApplyGrantedPermissionUseCase
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchRequest
import org.kde.kdeconnect.feature.navigation.deeplink.LaunchTarget

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val dispatchers = testDispatchers(dispatcher)
    private val localDevice = FakeLocalDeviceRepository("Phone")
    private val connections = FakeDeviceConnections()
    private val lastDevice = FakeLastDeviceRepository()
    private val fake = FakeDevice("a")
    private val deviceRepository = FakeDeviceRepository(fake)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): MainViewModel {
        val refreshConnections = RefreshConnectionsUseCase(connections, dispatchers)
        return MainViewModel(
            ObserveLocalDeviceNameUseCase(localDevice, dispatchers),
            refreshConnections,
            ApplyGrantedPermissionUseCase(refreshConnections, deviceRepository),
            AnswerPairingUseCase(deviceRepository, dispatchers),
            GetLaunchTargetUseCase(deviceRepository),
            GetLastDeviceUseCase(lastDevice, deviceRepository),
            SetLastDeviceUseCase(lastDevice, dispatchers),
        )
    }

    @Test
    fun theOtherDevicesLearnTheNewName() = runTest(dispatcher) {
        viewModel()
        assertEquals(0, connections.refreshCount)
        localDevice.setName("Other")
        assertEquals(1, connections.refreshCount)
    }

    @Test
    fun remembersTheLastDeviceWhileItIsKnown() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertNull(viewModel.lastDeviceId())
        viewModel.onDeviceSelected("a")
        assertEquals("a", viewModel.lastDeviceId())
        deviceRepository.setDevices()
        assertNull(viewModel.lastDeviceId())
    }

    @Test
    fun answersThePairing() = runTest(dispatcher) {
        viewModel().onPairingAnswered("a", PairingAnswer.Accept)
        verify(exactly = 1) { fake.device.acceptPairing() }
    }

    @Test
    fun usesThePermissionsThatWereGranted() = runTest(dispatcher) {
        viewModel().onPermissionsGranted(AppPermission.entries.toSet())
        assertEquals(1, connections.refreshCount)
        assertEquals(1, deviceRepository.reloadCount)
    }

    @Test
    fun opensOnlyTheDevicesItKnows() = runTest(dispatcher) {
        val viewModel = viewModel()
        fun targetOf(deviceId: String) = viewModel.launchTargetOf(
            LaunchRequest(deviceId = deviceId, asksForDeviceList = false, rejectsPairing = false)
        )
        assertEquals(LaunchTarget.Device("a"), targetOf("a"))
        assertNotEquals(LaunchTarget.Device("b"), targetOf("b"))
    }
}
