/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation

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
import org.kde.kdeconnect.core.device.usecase.GetDeviceStatsUseCase
import org.kde.kdeconnect.feature.pluginlist.FakeDevicePluginsRepository
import org.kde.kdeconnect.feature.pluginlist.domain.model.DevicePlugins
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.GroupPluginsUseCase
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.ObserveDevicePluginsUseCase
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.SetPluginEnabledUseCase
import org.kde.kdeconnect.feature.pluginlist.pluginSummary

@OptIn(ExperimentalCoroutinesApi::class)
class PluginListViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel(plugins: DevicePlugins?): PluginListViewModel {
        val repository = FakeDevicePluginsRepository(plugins)
        val dispatchers = testDispatchers(dispatcher)
        return PluginListViewModel(
            "a",
            ObserveDevicePluginsUseCase(repository, dispatchers),
            GroupPluginsUseCase(),
            SetPluginEnabledUseCase(repository, dispatchers),
            GetDeviceStatsUseCase(FakeDeviceStatsRepository(), dispatchers),
        )
    }

    @Test
    fun turnsPluginsOnAndOff() = runTest(dispatcher) {
        val viewModel = viewModel(DevicePlugins("Laptop", listOf(pluginSummary("x"), pluginSummary("y"))))
        assertEquals("Laptop", viewModel.state.value.deviceName)
        viewModel.onAction(PluginListAction.SetPluginEnabled("y", isEnabled = false))
        assertEquals(listOf(true, false), viewModel.state.value.sections.single().plugins.map { it.isEnabled })
    }

    @Test
    fun readsTheStatsOnlyToShowThem() = runTest(dispatcher) {
        val viewModel = viewModel(DevicePlugins("Laptop", emptyList()))
        assertNull(viewModel.state.value.stats)
        viewModel.onAction(PluginListAction.ShowStats)
        assertEquals("stats of a", viewModel.state.value.stats)
        viewModel.onAction(PluginListAction.HideStats)
        assertNull(viewModel.state.value.stats)
    }

    @Test
    fun closesIfTheDeviceIsNotKnown() = runTest(dispatcher) {
        assertEquals(PluginListEvent.Close, viewModel(null).events.first())
    }
}
