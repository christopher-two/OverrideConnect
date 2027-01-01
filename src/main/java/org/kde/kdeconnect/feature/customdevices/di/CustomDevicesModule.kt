/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.customdevices.di

import org.kde.kdeconnect.core.connection.CustomDeviceHosts
import org.kde.kdeconnect.feature.customdevices.data.repository.CustomDevicesRepositoryImpl
import org.kde.kdeconnect.feature.customdevices.data.repository.HostReachabilityRepositoryImpl
import org.kde.kdeconnect.feature.customdevices.domain.repository.CustomDevicesRepository
import org.kde.kdeconnect.feature.customdevices.domain.repository.HostReachabilityRepository
import org.kde.kdeconnect.feature.customdevices.domain.usecase.GetCustomHostsUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.PingHostUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.RemoveCustomHostUseCase
import org.kde.kdeconnect.feature.customdevices.domain.usecase.SaveCustomHostUseCase
import org.kde.kdeconnect.feature.customdevices.presentation.CustomDevicesViewModel
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val customDevicesModule = module {
    single<CustomDevicesRepository> {
        CustomDevicesRepositoryImpl(DefaultPreferences.get(androidContext()))
    } bind CustomDeviceHosts::class
    single<HostReachabilityRepository> { HostReachabilityRepositoryImpl() }

    factoryOf(::GetCustomHostsUseCase)
    factoryOf(::SaveCustomHostUseCase)
    factoryOf(::RemoveCustomHostUseCase)
    factoryOf(::PingHostUseCase)

    viewModelOf(::CustomDevicesViewModel)
}
