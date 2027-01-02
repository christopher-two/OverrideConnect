/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.repository

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.core.testing.FakeDevice
import org.kde.kdeconnect.core.testing.FakeDeviceRepository
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.core.testing.MockSharedPreference
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextValue
import org.kde.kdeconnect.core.device.plugin.Plugin

@OptIn(ExperimentalCoroutinesApi::class)
class PluginSettingsRepositoryImplTest {

    private val appPreferences = MockSharedPreference()
    private val pluginPreferences = MockSharedPreference()
    private val context: Context = MockContext.create(appPreferences) {
        every { getString(any()) } answers { "res${firstArg<Int>()}" }
    }
    private val device = FakeDevice("a")
    private val repository = PluginSettingsRepositoryImpl(context, FakeDeviceRepository(device), pluginFactory = mockk(), hasFilmCatalog = false)

    private fun plugin(key: String): Plugin = mockk {
        every { pluginKey } returns key
        every { displayName } returns "name of $key"
        every { preferences } returns pluginPreferences
    }

    private fun addPlugin(key: String) {
        val plugin = plugin(key)
        every { device.device.getPluginIncludingWithoutPermissions(key) } returns plugin
    }

    private suspend fun valuesOf(key: String): SettingValues =
        checkNotNull(repository.observe("a", key).first()?.values)

    @Test
    fun startsWithTheDefaults() = runTest {
        addPlugin(PluginKeys.PRESENTER)
        val values = valuesOf(PluginKeys.PRESENTER)
        assertEquals(mapOf(SwitchSetting.PresenterVolumeKeys to true), values.switches)
        assertEquals(mapOf(NumberSetting.PresenterSensitivity to 50), values.numbers)
        assertEquals(emptyMap<TextSetting, TextValue>(), values.texts)
    }

    @Test
    fun theKeyboardOfTheTouchpadStartsClosed() = runTest {
        addPlugin(PluginKeys.MOUSEPAD)
        assertFalse(valuesOf(PluginKeys.MOUSEPAD).isOn(SwitchSetting.ShowKeyboardAtStart))
    }

    @Test
    fun whatIsChangedIsSeenAtOnce() = runTest(UnconfinedTestDispatcher()) {
        addPlugin(PluginKeys.PRESENTER)
        val seen = mutableListOf<Int?>()
        backgroundScope.launch {
            repository.observe("a", PluginKeys.PRESENTER).collect {
                seen += it?.values?.numbers?.get(NumberSetting.PresenterSensitivity)
            }
        }
        repository.change("a", SettingChange.Number(NumberSetting.PresenterSensitivity, 80))
        assertEquals(listOf(50, 80), seen)
    }

    @Test
    fun theChoicesOfTheWholeAppAreKeptApart() = runTest {
        addPlugin(PluginKeys.MPRIS)
        repository.change("a", SettingChange.Switch(SwitchSetting.Lyrics, isOn = true))
        repository.change("a", SettingChange.Switch(SwitchSetting.KeepWatching, isOn = false))
        assertEquals(setOf("mpris_lyrics_enabled"), appPreferences.all.keys)
        assertEquals(1, pluginPreferences.all.size)
        val values = valuesOf(PluginKeys.MPRIS)
        assertTrue(values.isOn(SwitchSetting.Lyrics))
        assertFalse(values.isOn(SwitchSetting.KeepWatching))
    }

    @Test
    fun onlyTelevisionsHaveTheSettingsOfTheRemote() = runTest {
        addPlugin(PluginKeys.MOUSEPAD)
        assertFalse(SwitchSetting.TvHome in valuesOf(PluginKeys.MOUSEPAD).switches)
        every { device.device.deviceType } returns DeviceType.TV
        assertTrue(SwitchSetting.TvHome in valuesOf(PluginKeys.MOUSEPAD).switches)
    }

    @Test
    fun anUnknownDeviceHasNothing() = runTest {
        assertNull(repository.observe("gone", PluginKeys.MPRIS).first())
    }
}
