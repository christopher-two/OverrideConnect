/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di

import org.kde.kdeconnect.app.connection.BackgroundServiceConnections
import org.kde.kdeconnect.app.connection.PairingNotifierImpl
import org.kde.kdeconnect.app.connection.ServiceNotificationFactory
import org.kde.kdeconnect.app.data.repository.LastDeviceRepositoryImpl
import org.kde.kdeconnect.app.domain.repository.LastDeviceRepository
import org.kde.kdeconnect.app.domain.usecase.GetLastDeviceUseCase
import org.kde.kdeconnect.app.domain.usecase.GetLaunchTargetUseCase
import org.kde.kdeconnect.app.domain.usecase.GetPermissionDialogUseCase
import org.kde.kdeconnect.app.domain.usecase.ReloadPluginsUseCase
import org.kde.kdeconnect.app.domain.usecase.SetLastDeviceUseCase
import org.kde.kdeconnect.app.navigation.AppScreensImpl
import org.kde.kdeconnect.app.plugins.PluginToolRunner
import org.kde.kdeconnect.app.presentation.MainViewModel
import org.kde.kdeconnect.app.presentation.PluginPermissionViewModel
import org.kde.kdeconnect.core.connection.DeviceConnections
import org.kde.kdeconnect.core.device.PairingNotifier
import org.kde.kdeconnect.core.navigation.AppScreens
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val shellModule = module {
    single<DeviceConnections> { BackgroundServiceConnections(androidContext(), get()) }
    single<PairingNotifier> { PairingNotifierImpl(androidContext()) }
    single { ServiceNotificationFactory(androidContext(), get()) }
    single<LastDeviceRepository> { LastDeviceRepositoryImpl(androidContext()) }
    single<AppScreens> { AppScreensImpl(androidContext()) }
    factoryOf(::PluginToolRunner)

    factoryOf(::GetLastDeviceUseCase)
    factoryOf(::SetLastDeviceUseCase)
    factoryOf(::GetLaunchTargetUseCase)
    factoryOf(::GetPermissionDialogUseCase)
    factoryOf(::ReloadPluginsUseCase)

    viewModelOf(::MainViewModel)
    viewModelOf(::PluginPermissionViewModel)
}
