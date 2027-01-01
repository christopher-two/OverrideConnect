/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.presentation

import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.connection.FakeDeviceConnections
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.FakeDevice
import org.kde.kdeconnect.core.device.FakeDeviceRepository
import org.kde.kdeconnect.core.device.PairingEvent
import org.kde.kdeconnect.core.device.usecase.AnswerPairingUseCase
import org.kde.kdeconnect.feature.device.FakeDeviceControlRepository
import org.kde.kdeconnect.feature.device.FakeDeviceDetailsRepository
import org.kde.kdeconnect.feature.device.deviceDetails
import org.kde.kdeconnect.feature.device.domain.usecase.GetEncryptionInfoUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.HidePairingNotificationUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.ObserveDeviceUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.ObservePairingEventsUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.RequestPairingUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.TogglePlaybackUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.UnpairDeviceUseCase
import org.kde.kdeconnect.feature.device.nowPlaying

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val dispatchers = testDispatchers(dispatcher)
    private val details = FakeDeviceDetailsRepository(deviceDetails())
    private val control = FakeDeviceControlRepository()
    private val connections = FakeDeviceConnections()
    private val fake = FakeDevice("a")

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel() = DeviceViewModel(
        "a",
        ObserveDeviceUseCase(details, dispatchers),
        ObservePairingEventsUseCase(details, dispatchers),
        AnswerPairingUseCase(FakeDeviceRepository(fake), dispatchers),
        RequestPairingUseCase(control, dispatchers),
        UnpairDeviceUseCase(control, dispatchers),
        HidePairingNotificationUseCase(control, dispatchers),
        GetEncryptionInfoUseCase(details, dispatchers),
        TogglePlaybackUseCase(control, dispatchers),
        RefreshConnectionsUseCase(connections, dispatchers),
    )

    @Test
    fun closesIfTheDeviceIsNotKnown() = runTest(dispatcher) {
        details.device.value = null
        assertEquals(DeviceEvent.Close, viewModel().events.first())
    }

    @Test
    fun showsWhyThePairingFailedUntilTheNextTry() = runTest(dispatcher) {
        val viewModel = viewModel()
        details.pairingEvents.emit(PairingEvent.Failed("Timed out"))
        assertEquals("Timed out", viewModel.state.value.pairingError)
        viewModel.onAction(DeviceAction.RequestPairing)
        assertNull(viewModel.state.value.pairingError)
        assertEquals(listOf("requestPairing"), control.calls)
    }

    @Test
    fun aRequestOfTheOtherDeviceIsANewTry() = runTest(dispatcher) {
        val viewModel = viewModel()
        details.pairingEvents.emit(PairingEvent.Failed("Canceled"))
        details.pairingEvents.emit(PairingEvent.RequestedByPeer)
        assertNull(viewModel.state.value.pairingError)
    }

    @Test
    fun hidesTheNotificationOnlyWhileTheScreenIsSeen() = runTest(dispatcher) {
        val viewModel = viewModel()
        details.pairingEvents.emit(PairingEvent.RequestedByPeer)
        assertEquals(emptyList<String>(), control.calls)
        viewModel.onAction(DeviceAction.ScreenStarted)
        assertEquals(1, control.calls.size)
        details.pairingEvents.emit(PairingEvent.RequestedByPeer)
        assertEquals(List(2) { "hidePairingNotification" }, control.calls)
        viewModel.onAction(DeviceAction.ScreenStopped)
        details.pairingEvents.emit(PairingEvent.RequestedByPeer)
        assertEquals(2, control.calls.size)
    }

    @Test
    fun rejectingOrUnpairingLeavesTheScreen() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DeviceAction.RejectPairing)
        verify(exactly = 1) { fake.device.cancelPairing() }
        assertEquals(DeviceEvent.Close, viewModel.events.first())
        viewModel.onAction(DeviceAction.Unpair)
        assertEquals(listOf("unpair"), control.calls)
        assertEquals(DeviceEvent.Close, viewModel.events.first())
    }

    @Test
    fun acceptingOrCancellingStays() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DeviceAction.AcceptPairing)
        verify(exactly = 1) { fake.device.acceptPairing() }
        viewModel.onAction(DeviceAction.CancelPairing)
        verify(exactly = 1) { fake.device.cancelPairing() }
        assertNull(withTimeoutOrNull(100) { viewModel.events.first() })
    }

    @Test
    fun announcesThePairingIfItIsSeen() = runTest(dispatcher) {
        val viewModel = viewModel()
        details.pairingEvents.emit(PairingEvent.Paired)
        assertNull(withTimeoutOrNull(100) { viewModel.events.first() })
        viewModel.onAction(DeviceAction.ScreenStarted)
        details.pairingEvents.emit(PairingEvent.Paired)
        assertEquals(DeviceEvent.PairingSucceeded, viewModel.events.first())
    }

    @Test
    fun readsTheEncryptionOnlyToShowIt() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DeviceAction.ShowEncryption)
        assertEquals("remote", viewModel.state.value.encryptionInfo?.remoteFingerprint)
        viewModel.onAction(DeviceAction.HideEncryption)
        assertNull(viewModel.state.value.encryptionInfo)
    }

    @Test
    fun pausesThePlayerOnShow() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(DeviceAction.TogglePlayback)
        assertEquals(emptyList<String>(), control.calls)
        details.device.value = deviceDetails(nowPlaying = nowPlaying("spotify"))
        viewModel.onAction(DeviceAction.TogglePlayback)
        assertEquals(listOf("togglePlayback spotify"), control.calls)
    }
}
