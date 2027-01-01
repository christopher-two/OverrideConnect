/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.common.dispatchers.testDispatchers
import org.kde.kdeconnect.core.device.FakeDeviceStatsRepository
import org.kde.kdeconnect.core.device.PluginKeys
import org.kde.kdeconnect.core.device.usecase.GetDeviceStatsUseCase
import org.kde.kdeconnect.feature.pluginsettings.FakePluginSettingsRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSettings
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ChangePluginSettingUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ObservePluginSettingsUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class PluginSettingsViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val settings = PluginSettings("Presenter", SettingValues())

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(repository: FakePluginSettingsRepository): PluginSettingsViewModel {
        val dispatchers = testDispatchers(dispatcher)
        return PluginSettingsViewModel(
            deviceId = "a",
            pluginKey = PluginKeys.PRESENTER,
            observePluginSettings = ObservePluginSettingsUseCase(repository, dispatchers),
            changePluginSetting = ChangePluginSettingUseCase(repository, dispatchers),
            getDeviceStats = GetDeviceStatsUseCase(FakeDeviceStatsRepository(), dispatchers),
        )
    }

    @Test
    fun followsThePlugin() = runTest(dispatcher) {
        val repository = FakePluginSettingsRepository(settings)
        val viewModel = viewModel(repository)
        assertEquals(settings, viewModel.state.value.settings)
        repository.settings.value = settings.copy(values = null)
        assertNull(viewModel.state.value.settings?.values)
    }

    @Test
    fun savesWhatIsChanged() = runTest(dispatcher) {
        val repository = FakePluginSettingsRepository(settings)
        val change = SettingChange.Switch(SwitchSetting.PresenterVolumeKeys, isOn = false)
        viewModel(repository).onAction(PluginSettingsAction.Change(change))
        assertEquals(listOf(change), repository.changes)
    }

    @Test
    fun readsTheStatsOnlyToShowThem() = runTest(dispatcher) {
        val viewModel = viewModel(FakePluginSettingsRepository(settings))
        assertNull(viewModel.state.value.stats)
        viewModel.onAction(PluginSettingsAction.ShowStats)
        assertEquals("stats of a", viewModel.state.value.stats)
        viewModel.onAction(PluginSettingsAction.HideStats)
        assertNull(viewModel.state.value.stats)
    }

    @Test
    fun closesIfTheDeviceIsNotKnown() = runTest(dispatcher) {
        assertEquals(PluginSettingsEvent.Close, viewModel(FakePluginSettingsRepository(null)).events.first())
    }
}
