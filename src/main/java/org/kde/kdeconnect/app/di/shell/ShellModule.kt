/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.shell

import org.kde.kdeconnect.app.connection.BackgroundServiceConnections
import org.kde.kdeconnect.app.connection.PairingNotifierImpl
import org.kde.kdeconnect.app.connection.ServiceNotificationFactory
import org.kde.kdeconnect.app.domain.usecase.GetLaunchTargetUseCase
import org.kde.kdeconnect.app.navigation.AppScreensImpl
import org.kde.kdeconnect.app.presentation.MainViewModel
import org.kde.kdeconnect.core.connection.DeviceConnections
import org.kde.kdeconnect.core.device.PairingNotifier
import org.kde.kdeconnect.plugins.AppScreens
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val shellModule = module {
    single<DeviceConnections> { BackgroundServiceConnections(androidContext(), get()) }
    single<PairingNotifier> { PairingNotifierImpl(androidContext()) }
    single { ServiceNotificationFactory(androidContext(), get()) }
    single<AppScreens> { AppScreensImpl(androidContext()) }

    factoryOf(::GetLaunchTargetUseCase)

    viewModelOf(::MainViewModel)
}
