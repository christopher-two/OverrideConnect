/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.permission

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginDialogSpec
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.testDispatchers
import org.kde.kdeconnect.feature.pluginsettings.FakePluginSettingsRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ChangePluginSettingUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetPermissionDialogUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ReloadPluginsUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class PluginPermissionViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val required = mockk<PluginDialogSpec>()
    private val optional = mockk<PluginDialogSpec>()
    private val fake = FakeDevice("a").apply {
        val plugin = mockk<Plugin> {
            every { permissionExplanationDialog } returns required
            every { optionalPermissionExplanationDialog } returns optional
        }
        every { device.getPluginIncludingWithoutPermissions(any()) } returns null
        every { device.getPluginIncludingWithoutPermissions("SharePlugin") } returns plugin
    }
    private val deviceRepository = FakeDeviceRepository(fake)
    private val settings = FakePluginSettingsRepository(null)

    @Before
    fun setup() = Dispatchers.setMain(dispatcher)

    @After
    fun cleanup() = Dispatchers.resetMain()

    private fun viewModel() = PluginPermissionViewModel(
        GetPermissionDialogUseCase(deviceRepository),
        ReloadPluginsUseCase(deviceRepository),
        ChangePluginSettingUseCase(settings, testDispatchers(dispatcher)),
    )

    @Test
    fun tellsTheRequiredPermissionFromTheOptionalOne() {
        assertEquals(required, viewModel().dialogOf("a", "SharePlugin", isOptional = false))
        assertEquals(optional, viewModel().dialogOf("a", "SharePlugin", isOptional = true))
    }

    @Test
    fun hasNothingToSayAboutWhatIsGone() {
        assertNull(viewModel().dialogOf("a", "PingPlugin", isOptional = false))
        assertNull(viewModel().dialogOf("b", "SharePlugin", isOptional = false))
    }

    @Test
    fun loadsThePluginsAgainWithTheNewPermissions() = runTest(dispatcher) {
        viewModel().onPermissionsChanged()
        assertEquals(1, deviceRepository.reloadCount)
    }

    @Test
    fun keepsTheFolderThatWasPicked() = runTest(dispatcher) {
        viewModel().onShareFolderPicked("a", "content://folder")
        assertEquals(listOf(SettingChange.Text(TextSetting.ShareFolder, "content://folder")), settings.changes)
    }
}
