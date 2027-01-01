/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.di

import org.kde.kdeconnect.feature.pluginlist.data.repository.DevicePluginsRepositoryImpl
import org.kde.kdeconnect.feature.pluginlist.domain.repository.DevicePluginsRepository
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.GroupPluginsUseCase
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.ObserveDevicePluginsUseCase
import org.kde.kdeconnect.feature.pluginlist.domain.usecase.SetPluginEnabledUseCase
import org.kde.kdeconnect.feature.pluginlist.presentation.PluginListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val pluginListModule = module {
    single<DevicePluginsRepository> { DevicePluginsRepositoryImpl(get(), get()) }

    factoryOf(::ObserveDevicePluginsUseCase)
    factoryOf(::GroupPluginsUseCase)
    factoryOf(::SetPluginEnabledUseCase)

    viewModelOf(::PluginListViewModel)
}
