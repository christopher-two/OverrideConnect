/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.permission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.kde.kdeconnect.core.device.plugin.PluginDialogSpec
import org.kde.kdeconnect.feature.pluginsettings.domain.model.SettingChange
import org.kde.kdeconnect.feature.pluginsettings.domain.model.TextSetting
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ChangePluginSettingUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetPermissionDialogUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ReloadPluginsUseCase

class PluginPermissionViewModel(
    private val getPermissionDialog: GetPermissionDialogUseCase,
    private val reloadPlugins: ReloadPluginsUseCase,
    private val changePluginSetting: ChangePluginSettingUseCase,
) : ViewModel() {

    fun dialogOf(deviceId: String, pluginKey: String, isOptional: Boolean): PluginDialogSpec? =
        getPermissionDialog(deviceId, pluginKey, isOptional)

    fun onPermissionsChanged() {
        viewModelScope.launch { reloadPlugins() }
    }

    fun onShareFolderPicked(deviceId: String, uri: String) {
        viewModelScope.launch { changePluginSetting(deviceId, SettingChange.Text(TextSetting.ShareFolder, uri)) }
    }
}
