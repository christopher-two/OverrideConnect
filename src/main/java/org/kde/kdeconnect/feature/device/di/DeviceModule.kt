/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.di

import org.kde.kdeconnect.feature.device.data.repository.DeviceControlRepositoryImpl
import org.kde.kdeconnect.feature.device.data.repository.DeviceDetailsRepositoryImpl
import org.kde.kdeconnect.feature.device.domain.repository.DeviceControlRepository
import org.kde.kdeconnect.feature.device.domain.repository.DeviceDetailsRepository
import org.kde.kdeconnect.feature.device.domain.usecase.GetEncryptionInfoUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.HidePairingNotificationUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.ObserveDeviceUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.ObservePairingEventsUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.RequestPairingUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.TogglePlaybackUseCase
import org.kde.kdeconnect.feature.device.domain.usecase.UnpairDeviceUseCase
import org.kde.kdeconnect.feature.device.presentation.DeviceViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val deviceModule = module {
    single<DeviceDetailsRepository> { DeviceDetailsRepositoryImpl(get(), get(), get()) }
    single<DeviceControlRepository> { DeviceControlRepositoryImpl(get()) }

    factoryOf(::ObserveDeviceUseCase)
    factoryOf(::ObservePairingEventsUseCase)
    factoryOf(::GetEncryptionInfoUseCase)
    factoryOf(::RequestPairingUseCase)
    factoryOf(::UnpairDeviceUseCase)
    factoryOf(::HidePairingNotificationUseCase)
    factoryOf(::TogglePlaybackUseCase)

    viewModelOf(::DeviceViewModel)
}
