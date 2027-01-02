/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.presentation

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.customdevices.FakeCustomDevicesRepository
import org.kde.kdeconnect.feature.customdevices.FakeHostReachabilityRepository
import org.kde.kdeconnect.feature.customdevices.domain.model.HostError
import org.kde.kdeconnect.feature.customdevices.domain.usecase.GetCustomHostsUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.PingHostUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.RemoveCustomHostUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.SaveCustomHostUseCase
import org.kde.kdeconnect.feature.customdevices.host

@OptIn(ExperimentalCoroutinesApi::class)
class CustomDevicesViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeCustomDevicesRepository("a.local", "b.local")

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()): CustomDevicesViewModel {
        val dispatchers = AppDispatchers(main = dispatcher, io = dispatcher)
        return CustomDevicesViewModel(
            savedStateHandle,
            GetCustomHostsUseCase(repository, dispatchers),
            SaveCustomHostUseCase(repository, dispatchers),
            RemoveCustomHostUseCase(repository, dispatchers),
            PingHostUseCase(FakeHostReachabilityRepository(mapOf("a.local" to 12)), dispatchers),
        )
    }

    private val CustomDevicesViewModel.hostNames get() = state.value.devices.map { it.host.value }

    @Test
    fun listsTheDevicesAndPingsThem() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.isLoading)
        advanceUntilIdle()
        assertEquals(listOf("a.local", "b.local"), viewModel.hostNames)
        assertEquals(
            listOf(PingState.Success(12), PingState.Failed),
            viewModel.state.value.devices.map { it.pingState },
        )
    }

    @Test
    fun addingClearsTheFormOnlyIfTheHostWasSaved() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(CustomDevicesAction.NewHostChange("a.local"))
        viewModel.onAction(CustomDevicesAction.AddDevice)
        advanceUntilIdle()
        assertEquals(HostFormState("a.local", HostError.Duplicate), viewModel.state.value.addForm)

        viewModel.onAction(CustomDevicesAction.NewHostChange("c.local"))
        assertNull(viewModel.state.value.addForm.error)
        viewModel.onAction(CustomDevicesAction.AddDevice)
        advanceUntilIdle()
        assertEquals(HostFormState(), viewModel.state.value.addForm)
        assertEquals(listOf("a.local", "b.local", "c.local"), viewModel.hostNames)
    }

    @Test
    fun editingStaysOpenUntilTheHostIsValid() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(CustomDevicesAction.StartEditing(host("b.local")))
        assertEquals("b.local", viewModel.state.value.editForm?.text)
        viewModel.onAction(CustomDevicesAction.EditedHostChange("not valid"))
        viewModel.onAction(CustomDevicesAction.ConfirmEditing)
        advanceUntilIdle()
        assertEquals(HostError.Invalid, viewModel.state.value.editForm?.error)

        viewModel.onAction(CustomDevicesAction.EditedHostChange("z.local"))
        viewModel.onAction(CustomDevicesAction.ConfirmEditing)
        advanceUntilIdle()
        assertNull(viewModel.state.value.editForm)
        assertEquals(listOf("a.local", "z.local"), viewModel.hostNames)
    }

    @Test
    fun deletedDeviceCanBeRestoredAsANewRow() = runTest(dispatcher) {
        val viewModel = viewModel()
        advanceUntilIdle()
        val (deleted, kept) = viewModel.state.value.devices
        viewModel.onAction(CustomDevicesAction.DeleteDevice(deleted.host))
        advanceUntilIdle()
        assertEquals(listOf(kept), viewModel.state.value.devices)
        assertEquals(CustomDevicesEvent.DeviceDeleted(deleted.host), viewModel.events.first())

        viewModel.onAction(CustomDevicesAction.UndoDeletion(deleted.host))
        advanceUntilIdle()
        assertEquals(listOf("a.local", "b.local"), viewModel.hostNames)
        assertNotEquals(deleted.id, viewModel.state.value.devices.first().id)
        assertEquals(kept, viewModel.state.value.devices.last())
    }

    @Test
    fun whatWasBeingTypedSurvivesARestart() = runTest(dispatcher) {
        val savedStateHandle = SavedStateHandle()
        viewModel(savedStateHandle).run {
            onAction(CustomDevicesAction.NewHostChange("new"))
            onAction(CustomDevicesAction.StartEditing(host("a.local")))
            onAction(CustomDevicesAction.EditedHostChange("edited"))
        }
        val restored = viewModel(savedStateHandle).state.value
        assertEquals(HostFormState("new"), restored.addForm)
        assertEquals(HostFormState("edited", editedHost = host("a.local")), restored.editForm)
    }
}
