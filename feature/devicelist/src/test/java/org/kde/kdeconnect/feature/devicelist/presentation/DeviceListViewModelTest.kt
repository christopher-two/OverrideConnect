/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.devicelist.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.connection.NetworkAvailabilityImpl
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.core.testing.FakeDeviceConnections
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.FakeLocalDeviceRepository
import org.kde.kdeconnect.core.testing.FakeNetworkTrustPolicy
import org.kde.kdeconnect.core.testing.testDispatchers
import org.kde.kdeconnect.feature.devicelist.FakeDeviceSummaryRepository
import org.kde.kdeconnect.feature.devicelist.data.repository.FakeAppPermissionRepository
import org.kde.kdeconnect.feature.devicelist.deviceSummary
import org.kde.kdeconnect.feature.devicelist.domain.model.AppPermission
import org.kde.kdeconnect.feature.devicelist.domain.model.DeviceList
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ApplyGrantedPermissionUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.GetMissingPermissionsUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ObserveDeviceListUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ObserveNetworkStatusUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.RequestPermissionUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceListViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val dispatchers = testDispatchers(dispatcher)
    private val localDevice = FakeLocalDeviceRepository("Phone")
    private val devices = FakeDeviceSummaryRepository(deviceSummary("a"))
    private val networkAvailability = NetworkAvailabilityImpl()
    private val networkTrustPolicy = FakeNetworkTrustPolicy()
    private val permissions = FakeAppPermissionRepository(*AppPermission.entries.toTypedArray())
    private val connections = FakeDeviceConnections()
    private val deviceRepository = FakeDeviceRepository()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(): DeviceListViewModel {
        val refreshConnections = RefreshConnectionsUseCase(connections, dispatchers)
        return DeviceListViewModel(
            ObserveLocalDeviceNameUseCase(localDevice, dispatchers),
            ObserveDeviceListUseCase(devices, dispatchers),
            ObserveNetworkStatusUseCase(networkAvailability, networkTrustPolicy, dispatchers),
            GetMissingPermissionsUseCase(permissions, dispatchers),
            RequestPermissionUseCase(permissions, dispatchers),
            ApplyGrantedPermissionUseCase(refreshConnections, deviceRepository),
            refreshConnections,
        )
    }

    @Test
    fun showsTheDevicesAndTheNameOfThisOne() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.isLoading)
        advanceUntilIdle()
        assertEquals(
            DeviceListState(
                isLoading = false,
                thisDeviceName = "Phone",
                devices = DeviceList(connected = listOf(deviceSummary("a"))),
            ),
            viewModel.state.value,
        )
        localDevice.setName("Other")
        devices.devices.value = emptyList()
        advanceUntilIdle()
        assertEquals("Other", viewModel.state.value.thisDeviceName)
        assertTrue(viewModel.state.value.isEmpty)
    }

    @Test
    fun checksAgainWhenTheUserComesBack() = runTest(dispatcher) {
        permissions.granted -= AppPermission.Notifications
        val viewModel = viewModel()
        advanceUntilIdle()
        assertEquals(listOf(DeviceListWarning.NoNotificationsPermission), viewModel.state.value.warnings)

        permissions.granted += AppPermission.Notifications
        networkTrustPolicy.isNetworkTrusted = false
        viewModel.onAction(DeviceListAction.ScreenResumed)
        advanceUntilIdle()
        assertEquals(listOf(DeviceListWarning.UntrustedNetwork), viewModel.state.value.warnings)
    }

    @Test
    fun warnsWhenTheNetworkGoes() = runTest(dispatcher) {
        devices.devices.value = emptyList()
        val viewModel = viewModel()
        networkAvailability.update(false)
        advanceUntilIdle()
        assertEquals(listOf(DeviceListWarning.NoNetwork), viewModel.state.value.warnings)
        networkAvailability.update(true)
        advanceUntilIdle()
        assertEquals(emptyList<DeviceListWarning>(), viewModel.state.value.warnings)
    }

    @Test
    fun refreshesForAWhile() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DeviceListAction.Refresh)
        viewModel.onAction(DeviceListAction.Refresh)
        advanceTimeBy(1000)
        assertTrue(viewModel.state.value.isRefreshing)
        advanceTimeBy(1000)
        assertFalse(viewModel.state.value.isRefreshing)
        // Asking twice while it looks is the same as once
        assertEquals(1, connections.refreshCount)
    }

    @Test
    fun asksForThePermissionAndUsesIt() = runTest(dispatcher) {
        permissions.granted -= AppPermission.LocalNetwork
        val viewModel = viewModel()
        viewModel.onAction(DeviceListAction.RequestPermission(AppPermission.LocalNetwork, canExplain = false))
        assertEquals(DeviceListEvent.RequestPermission(AppPermission.LocalNetwork), viewModel.events.first())

        permissions.granted += AppPermission.LocalNetwork
        viewModel.onAction(DeviceListAction.PermissionGranted(AppPermission.LocalNetwork))
        advanceUntilIdle()
        assertEquals(emptyList<DeviceListWarning>(), viewModel.state.value.warnings)
        assertEquals(1, connections.refreshCount)
    }
}
