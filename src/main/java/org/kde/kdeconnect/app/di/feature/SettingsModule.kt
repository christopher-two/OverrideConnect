/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.feature

import org.kde.kdeconnect.feature.settings.data.repository.AppearanceRepositoryImpl
import org.kde.kdeconnect.feature.settings.data.repository.LogRepositoryImpl
import org.kde.kdeconnect.feature.settings.data.repository.ServiceSettingsRepositoryImpl
import org.kde.kdeconnect.feature.settings.domain.repository.AppearanceRepository
import org.kde.kdeconnect.feature.settings.domain.repository.LogRepository
import org.kde.kdeconnect.feature.settings.domain.repository.ServiceSettingsRepository
import org.kde.kdeconnect.feature.settings.domain.usecase.CleanDeviceNameUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ExportLogsUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveAppearanceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveConnectionSettingsUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.ObserveServiceNotificationUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.RenameLocalDeviceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetAppearanceUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetBluetoothEnabledUseCase
import org.kde.kdeconnect.feature.settings.domain.usecase.SetServiceNotificationVisibleUseCase
import org.kde.kdeconnect.feature.settings.presentation.SettingsViewModel
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.kde.kdeconnect_tp.BuildConfig
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val settingsModule = module {
    single<AppearanceRepository> { AppearanceRepositoryImpl(DefaultPreferences.get(androidContext())) }
    single<ServiceSettingsRepository> {
        ServiceSettingsRepositoryImpl(androidContext(), DefaultPreferences.get(androidContext()))
    }
    single<LogRepository> { LogRepositoryImpl(androidContext(), BuildConfig.VERSION_NAME) }

    factoryOf(::ObserveAppearanceUseCase)
    factoryOf(::SetAppearanceUseCase)
    factoryOf(::ObserveConnectionSettingsUseCase)
    factoryOf(::SetBluetoothEnabledUseCase)
    factoryOf(::ObserveServiceNotificationUseCase)
    factoryOf(::SetServiceNotificationVisibleUseCase)
    factoryOf(::CleanDeviceNameUseCase)
    factoryOf(::RenameLocalDeviceUseCase)
    factoryOf(::ExportLogsUseCase)

    viewModelOf(::SettingsViewModel)
}
