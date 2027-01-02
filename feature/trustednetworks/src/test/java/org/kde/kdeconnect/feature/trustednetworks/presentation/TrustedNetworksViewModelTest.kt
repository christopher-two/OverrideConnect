/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.presentation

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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.trustednetworks.FakeTrustedNetworksRepository
import org.kde.kdeconnect.feature.trustednetworks.FakeWifiNetworkRepository
import org.kde.kdeconnect.feature.trustednetworks.domain.policy.TrustedNetworksPolicy
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.AddTrustedNetworkUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.GetTrustedNetworksUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.RemoveTrustedNetworkUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.SetAnyNetworkTrustedUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class TrustedNetworksViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val wifi = FakeWifiNetworkRepository(current = "Cafe")

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(trusted: FakeTrustedNetworksRepository): TrustedNetworksViewModel {
        val dispatchers = AppDispatchers(main = dispatcher, io = dispatcher)
        return TrustedNetworksViewModel(
            GetTrustedNetworksUseCase(trusted, wifi, TrustedNetworksPolicy(trusted, wifi), dispatchers),
            SetAnyNetworkTrustedUseCase(trusted, wifi, dispatchers),
            AddTrustedNetworkUseCase(trusted, dispatchers),
            RemoveTrustedNetworkUseCase(trusted, dispatchers),
        )
    }

    @Test
    fun loadsTheStoredChoices() = runTest(dispatcher) {
        val viewModel = viewModel(FakeTrustedNetworksRepository(false, listOf("Home")))
        assertTrue(viewModel.state.value.isLoading)
        advanceUntilIdle()
        assertEquals(
            TrustedNetworksState(
                isLoading = false,
                isAnyNetworkTrusted = false,
                networks = listOf("Home"),
                addableNetwork = "Cafe",
            ),
            viewModel.state.value,
        )
    }

    @Test
    fun addedNetworkIsListedAndNoLongerOffered() = runTest(dispatcher) {
        val viewModel = viewModel(FakeTrustedNetworksRepository(false))
        viewModel.onAction(TrustedNetworksAction.AddNetwork("Cafe"))
        viewModel.onAction(TrustedNetworksAction.AddNetwork("Cafe"))
        advanceUntilIdle()
        assertEquals(listOf("Cafe"), viewModel.state.value.networks)
        assertNull(viewModel.state.value.addableNetwork)
    }

    @Test
    fun networkIsDeletedOnlyAfterConfirming() = runTest(dispatcher) {
        val viewModel = viewModel(FakeTrustedNetworksRepository(false, listOf("Home", "Office")))
        viewModel.onAction(TrustedNetworksAction.RequestDeletion("Home"))
        assertEquals("Home", viewModel.state.value.networkToDelete)
        viewModel.onAction(TrustedNetworksAction.DismissDeletion)
        viewModel.onAction(TrustedNetworksAction.ConfirmDeletion)
        advanceUntilIdle()
        assertEquals(listOf("Home", "Office"), viewModel.state.value.networks)

        viewModel.onAction(TrustedNetworksAction.RequestDeletion("Home"))
        viewModel.onAction(TrustedNetworksAction.ConfirmDeletion)
        advanceUntilIdle()
        assertNull(viewModel.state.value.networkToDelete)
        assertEquals(listOf("Office"), viewModel.state.value.networks)
    }

    @Test
    fun permissionIsExplainedThenRequestedThenApplied() = runTest(dispatcher) {
        wifi.canIdentify = false
        val viewModel = viewModel(FakeTrustedNetworksRepository())
        viewModel.onAction(TrustedNetworksAction.TrustAnyNetworkChange(false))
        advanceUntilIdle()
        assertTrue(viewModel.state.value.isLocationPermissionDialogVisible)
        assertTrue(viewModel.state.value.isAnyNetworkTrusted)

        viewModel.onAction(TrustedNetworksAction.AcceptLocationPermissionDialog)
        assertFalse(viewModel.state.value.isLocationPermissionDialogVisible)
        assertEquals(TrustedNetworksEvent.RequestLocationPermission, viewModel.events.first())

        wifi.canIdentify = true
        viewModel.onAction(TrustedNetworksAction.LocationPermissionGranted)
        advanceUntilIdle()
        assertFalse(viewModel.state.value.isAnyNetworkTrusted)
        assertEquals("Cafe", viewModel.state.value.addableNetwork)
    }
}
