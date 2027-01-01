/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.presentation

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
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
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.connection.FakeDeviceConnections
import org.kde.kdeconnect.core.connection.usecase.RefreshConnectionsUseCase
import org.kde.kdeconnect.core.device.FakeLocalDeviceRepository
import org.kde.kdeconnect.core.device.usecase.ObserveLocalDeviceNameUseCase
import org.kde.kdeconnect.feature.customdevices.FakeCustomDevicesRepository
import org.kde.kdeconnect.feature.devicelist.FakeNetworkTrustPolicy
import org.kde.kdeconnect.feature.settings.FakeAppearanceRepository
import org.kde.kdeconnect.feature.settings.FakeLogRepository
import org.kde.kdeconnect.feature.settings.FakeServiceSettingsRepository
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.model.ColorSource
import org.kde.kdeconnect.feature.settings.domain.model.ColorSpecVersion
import org.kde.kdeconnect.feature.settings.domain.model.ConnectionSettings
import org.kde.kdeconnect.feature.settings.domain.model.ContrastLevel
import org.kde.kdeconnect.feature.settings.domain.model.PaletteStyle
import org.kde.kdeconnect.feature.settings.domain.model.ServiceNotification
import org.kde.kdeconnect.feature.settings.domain.model.ThemeMode
import org.kde.kdeconnect.feature.settings.domain.usecase.CleanDeviceNameUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ExportLogsUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveAppearanceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveConnectionSettingsUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveServiceNotificationUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.RenameLocalDeviceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetAppearanceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetBluetoothEnabledUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetServiceNotificationVisibleUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val dispatchers = testDispatchers(dispatcher)
    private val localDevice = FakeLocalDeviceRepository("Phone")
    private val service = FakeServiceSettingsRepository()
    private val trustPolicy = FakeNetworkTrustPolicy()
    private val logs = FakeLogRepository()
    private val connections = FakeDeviceConnections()
    private val appearance = Appearance(
        themeMode = ThemeMode.System,
        colorSource = ColorSource.Custom,
        canUseWallpaper = true,
        seedColor = 1,
        paletteStyle = PaletteStyle.TonalSpot,
        contrast = ContrastLevel.Default,
        colorSpec = ColorSpecVersion.Spec2021,
    )

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()): SettingsViewModel {
        val appearanceRepository = FakeAppearanceRepository(appearance)
        return SettingsViewModel(
            savedStateHandle,
            ObserveLocalDeviceNameUseCase(localDevice, dispatchers),
            ObserveAppearanceUseCase(appearanceRepository, dispatchers),
            ObserveConnectionSettingsUseCase(
                trustPolicy,
                FakeCustomDevicesRepository("a.local", "b.local"),
                service,
                dispatchers,
            ),
            ObserveServiceNotificationUseCase(service, dispatchers),
            CleanDeviceNameUseCase(localDevice),
            RenameLocalDeviceUseCase(localDevice, dispatchers),
            SetAppearanceUseCase(appearanceRepository, dispatchers),
            SetBluetoothEnabledUseCase(service, RefreshConnectionsUseCase(connections, dispatchers), dispatchers),
            SetServiceNotificationVisibleUseCase(service, dispatchers),
            ExportLogsUseCase(logs, dispatchers),
        )
    }

    @Test
    fun showsTheSettingsAndFollowsThem() = runTest(dispatcher) {
        val viewModel = viewModel()
        assertEquals(
            SettingsState(
                deviceName = "Phone",
                appearance = appearance,
                connection = ConnectionSettings(
                    isAnyNetworkTrusted = true,
                    customHostCount = 2,
                    isBluetoothEnabled = false,
                ),
                notification = ServiceNotification.Shown,
            ),
            viewModel.state.value,
        )
        trustPolicy.isAnyNetworkTrusted.value = false
        assertEquals(false, viewModel.state.value.connection?.isAnyNetworkTrusted)
        viewModel.onAction(SettingsAction.ChangeAppearance(appearance.copy(seedColor = 2)))
        assertEquals(2, viewModel.state.value.appearance?.seedColor)
    }

    @Test
    fun renamesOnlyWithAValidName() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.StartRenaming)
        assertEquals(RenameFormState("Phone"), viewModel.state.value.renameForm)
        viewModel.onAction(SettingsAction.NameChange(" "))
        viewModel.onAction(SettingsAction.ConfirmRenaming)
        assertEquals(RenameFormState(" ", isInvalid = true), viewModel.state.value.renameForm)
        viewModel.onAction(SettingsAction.NameChange("My;Phone"))
        assertEquals(RenameFormState("MyPhone"), viewModel.state.value.renameForm)
        viewModel.onAction(SettingsAction.ConfirmRenaming)
        assertNull(viewModel.state.value.renameForm)
        assertEquals("MyPhone", viewModel.state.value.deviceName)
    }

    @Test
    fun whatWasBeingTypedSurvivesARestart() = runTest(dispatcher) {
        val savedStateHandle = SavedStateHandle()
        viewModel(savedStateHandle).run {
            onAction(SettingsAction.StartRenaming)
            onAction(SettingsAction.NameChange("Half"))
        }
        assertEquals(RenameFormState("Half"), viewModel(savedStateHandle).state.value.renameForm)
        viewModel(savedStateHandle).onAction(SettingsAction.CancelRenaming)
        assertNull(viewModel(savedStateHandle).state.value.renameForm)
    }

    @Test
    fun explainsTheBluetoothPermissionsBeforeAsking() = runTest(dispatcher) {
        service.hasPermissions = false
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.SetBluetoothEnabled(true))
        assertTrue(viewModel.state.value.isBluetoothPermissionExplained)
        assertFalse(service.isBluetoothEnabled.value)
        assertEquals(0, connections.refreshCount)

        viewModel.onAction(SettingsAction.AcceptBluetoothExplanation)
        assertFalse(viewModel.state.value.isBluetoothPermissionExplained)
        assertEquals(SettingsEvent.RequestBluetoothPermissions, viewModel.events.first())

        service.hasPermissions = true
        viewModel.onAction(SettingsAction.SetBluetoothEnabled(true))
        assertEquals(true, viewModel.state.value.connection?.isBluetoothEnabled)
        assertEquals(1, connections.refreshCount)
    }

    @Test
    fun bluetoothCanAlwaysBeTurnedOff() = runTest(dispatcher) {
        service.isBluetoothEnabled.value = true
        service.hasPermissions = false
        viewModel().onAction(SettingsAction.SetBluetoothEnabled(false))
        assertFalse(service.isBluetoothEnabled.value)
    }

    @Test
    fun theServiceLearnsAboutItsNotification() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.SetNotificationVisible(false))
        assertEquals(ServiceNotification.Hidden, viewModel.state.value.notification)
    }

    @Test
    fun exportsTheLogs() = runTest(dispatcher) {
        viewModel().onAction(SettingsAction.ExportLogs("content://file"))
        assertEquals(listOf("content://file"), logs.destinations)
    }
}
