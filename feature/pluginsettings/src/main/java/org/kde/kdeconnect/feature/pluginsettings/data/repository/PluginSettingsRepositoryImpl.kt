/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.repository

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.content.edit
import androidx.core.net.toUri
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.observeDevice
import org.kde.kdeconnect.core.device.observePluginChanges
import org.kde.kdeconnect.core.protocol.DeviceType
import org.kde.kdeconnect.feature.pluginsettings.data.preferences.SettingKeys
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NumberSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSettings
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingValues
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SwitchSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextValue
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.PluginSettingsRepository
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginFactory
import org.kde.kdeconnect.plugins.share.ShareDestination

/** @param hasFilmCatalog whether the app has a key to ask about films */
class PluginSettingsRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
    private val pluginFactory: PluginFactory,
    private val hasFilmCatalog: Boolean,
) : PluginSettingsRepository {

    private val keys = SettingKeys(context)

    private val appPreferences: SharedPreferences
        get() = DefaultPreferences.get(context)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observe(deviceId: String, pluginKey: String): Flow<PluginSettings?> =
        deviceRepository.observeDevice(deviceId)
            .flatMapLatest { it?.observeSettings(pluginKey) ?: flowOf(null) }
            .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun Device.observeSettings(pluginKey: String): Flow<PluginSettings> = observePluginChanges().flatMapLatest {
        val plugin = getPluginIncludingWithoutPermissions(pluginKey)
        if (plugin == null) {
            flowOf(PluginSettings(pluginFactory.getPluginInfo(pluginKey).displayName, values = null))
        } else {
            observeValues(this, plugin).map { PluginSettings(plugin.displayName, it) }
        }
    }

    override fun change(deviceId: String, change: SettingChange) {
        val setting = change.setting
        val preferences = if (keys.isOfWholeApp(setting)) {
            appPreferences
        } else {
            deviceRepository.getDevice(deviceId)?.getPluginIncludingWithoutPermissions(setting.pluginKey)?.preferences
        }
        val key = keys.of(setting)
        preferences?.edit {
            when (change) {
                is SettingChange.Switch -> putBoolean(key, change.isOn)
                is SettingChange.Number -> putInt(key, change.value)
                is SettingChange.Text -> putString(key, change.value)
            }
        }
        if (change is SettingChange.Text && change.setting == TextSetting.ShareFolder) useShareFolder(change.value)
    }

    /** The folder that was just chosen has to be in use, and stay within reach once the app closes. */
    private fun useShareFolder(uri: String) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri.toUri(),
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "The access to the chosen folder can't be kept", e)
        }
        appPreferences.edit { putBoolean(keys.of(SwitchSetting.CustomShareFolder), true) }
    }

    private fun observeValues(device: Device, plugin: Plugin): Flow<SettingValues> {
        val settings = (SwitchSetting.entries + NumberSetting.entries + TextSetting.entries)
            .filter { it.pluginKey == plugin.pluginKey }
        val (ofWholeApp, ofPlugin) = settings.partition(keys::isOfWholeApp)
        return merge(
            plugin.preferences.observeKeys(ofPlugin.map(keys::of).toSet()),
            appPreferences.observeKeys(ofWholeApp.map(keys::of).toSet()),
        ).map { readValues(device, plugin) }
    }

    private fun readValues(device: Device, plugin: Plugin): SettingValues {
        fun preferencesOf(setting: PluginSetting) =
            if (keys.isOfWholeApp(setting)) appPreferences else plugin.preferences

        val switches = SwitchSetting.entries
            .filter { it.pluginKey == plugin.pluginKey && makesSense(it, device) }
            .associateWith { preferencesOf(it).getBoolean(keys.of(it), it.default) }
        val numbers = NumberSetting.entries
            .filter { it.pluginKey == plugin.pluginKey }
            .associateWith { preferencesOf(it).getInt(keys.of(it), it.default) }
        val texts = TextSetting.entries
            .filter { it.pluginKey == plugin.pluginKey }
            .associateWith { setting ->
                val default = keys.defaultOf(setting)
                val value = preferencesOf(setting).getString(keys.of(setting), default) ?: default
                TextValue(value, labelOf(setting, value, switches))
            }
        return SettingValues(switches, numbers, texts)
    }

    private fun makesSense(setting: SwitchSetting, device: Device): Boolean = when (setting) {
        SwitchSetting.TvBack, SwitchSetting.TvHome, SwitchSetting.TvClose, SwitchSetting.HideTvTouchpad,
        -> device.deviceType == DeviceType.TV

        SwitchSetting.FilmCatalog -> hasFilmCatalog
        // Newer versions have the notification in the settings of Android
        SwitchSetting.ShareNotification -> Build.VERSION.SDK_INT < Build.VERSION_CODES.O
        else -> true
    }

    private fun labelOf(setting: TextSetting, value: String, switches: Map<SwitchSetting, Boolean>): String? =
        when (setting) {
            TextSetting.Ringtone -> ringtoneTitle(value)
            TextSetting.ShareFolder -> {
                val isCustom = switches[SwitchSetting.CustomShareFolder] == true && value.isNotEmpty()
                if (isCustom) value.toUri().path else ShareDestination.getDefaultDestinationDirectory().absolutePath
            }
            else -> null
        }

    /** Null if the ringtone is gone, or is somewhere that can't be read anymore. */
    private fun ringtoneTitle(uri: String): String? = try {
        RingtoneManager.getRingtone(context, uri.toUri())?.getTitle(context)
    } catch (e: RuntimeException) {
        Log.w(TAG, "The name of the ringtone can't be read", e)
        null
    }

    private companion object {
        const val TAG = "PluginSettings"
    }
}
