/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.feature

import org.kde.kdeconnect.feature.pluginsettings.data.apps.InstalledApps
import org.kde.kdeconnect.feature.pluginsettings.data.repository.NotificationAppRepositoryImpl
import org.kde.kdeconnect.feature.pluginsettings.data.repository.PluginSettingsRepositoryImpl
import org.kde.kdeconnect.feature.pluginsettings.data.repository.StorageLocationRepositoryImpl
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.PluginSettingsRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ChangePluginSettingUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.CheckStorageNameUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.DeleteStorageLocationsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.DescribeStorageFolderUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetNotificationAppsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetNotificationPrivacyUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.GetPermissionDialogUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ObservePluginSettingsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ObserveStorageLocationsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.ReloadPluginsUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SaveStorageLocationUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetAllNotificationAppsEnabledUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetNotificationAppEnabledUseCase
import org.kde.kdeconnect.feature.pluginsettings.domain.usecase.SetNotificationPrivacyUseCase
import org.kde.kdeconnect.feature.pluginsettings.presentation.notifications.NotificationAppsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.permission.PluginPermissionViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.settings.PluginSettingsViewModel
import org.kde.kdeconnect.feature.pluginsettings.presentation.storage.StorageLocationsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val pluginSettingsModule = module {
    single<PluginSettingsRepository> {
        PluginSettingsRepositoryImpl(androidContext(), get(), get(), hasFilmCatalog)
    }
    single<StorageLocationRepository> { StorageLocationRepositoryImpl(androidContext(), get()) }
    single<NotificationAppRepository> {
        NotificationAppRepositoryImpl(androidContext(), InstalledApps(androidContext()), get())
    }

    factoryOf(::ObservePluginSettingsUseCase)
    factoryOf(::ChangePluginSettingUseCase)
    factoryOf(::ObserveStorageLocationsUseCase)
    factoryOf(::DescribeStorageFolderUseCase)
    factoryOf(::CheckStorageNameUseCase)
    factoryOf(::SaveStorageLocationUseCase)
    factoryOf(::DeleteStorageLocationsUseCase)
    factoryOf(::GetNotificationAppsUseCase)
    factoryOf(::SetNotificationAppEnabledUseCase)
    factoryOf(::SetAllNotificationAppsEnabledUseCase)
    factoryOf(::GetNotificationPrivacyUseCase)
    factoryOf(::SetNotificationPrivacyUseCase)
    factoryOf(::GetPermissionDialogUseCase)
    factoryOf(::ReloadPluginsUseCase)

    viewModelOf(::PluginSettingsViewModel)
    viewModelOf(::StorageLocationsViewModel)
    viewModelOf(::NotificationAppsViewModel)
    viewModelOf(::PluginPermissionViewModel)
}
