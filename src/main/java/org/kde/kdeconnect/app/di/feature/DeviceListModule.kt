/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.feature

import org.kde.kdeconnect.feature.devicelist.data.repository.AppPermissionRepositoryImpl
import org.kde.kdeconnect.feature.devicelist.data.repository.DeviceSummaryRepositoryImpl
import org.kde.kdeconnect.feature.devicelist.domain.repository.AppPermissionRepository
import org.kde.kdeconnect.feature.devicelist.domain.repository.DeviceSummaryRepository
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ApplyGrantedPermissionUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.GetMissingPermissionsUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ObserveDeviceListUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.ObserveNetworkStatusUseCase
import org.kde.kdeconnect.feature.devicelist.domain.usecase.RequestPermissionUseCase
import org.kde.kdeconnect.feature.devicelist.presentation.DeviceListViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val deviceListModule = module {
    single<AppPermissionRepository> { AppPermissionRepositoryImpl(androidContext()) }
    single<DeviceSummaryRepository> { DeviceSummaryRepositoryImpl(get()) }

    factoryOf(::ObserveDeviceListUseCase)
    factoryOf(::ObserveNetworkStatusUseCase)
    factoryOf(::GetMissingPermissionsUseCase)
    factoryOf(::RequestPermissionUseCase)

    factoryOf(::ApplyGrantedPermissionUseCase)
    viewModelOf(::DeviceListViewModel)
}
