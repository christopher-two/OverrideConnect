/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.trustednetworks.di

import org.kde.kdeconnect.core.connection.NetworkTrustPolicy
import org.kde.kdeconnect.feature.trustednetworks.data.repository.TrustedNetworksRepositoryImpl
import org.kde.kdeconnect.feature.trustednetworks.data.repository.WifiNetworkRepositoryImpl
import org.kde.kdeconnect.feature.trustednetworks.domain.policy.TrustedNetworksPolicy
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.TrustedNetworksRepository
import org.kde.kdeconnect.feature.trustednetworks.domain.repository.WifiNetworkRepository
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.AddTrustedNetworkUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.GetTrustedNetworksUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.RemoveTrustedNetworkUseCase
import org.kde.kdeconnect.feature.trustednetworks.domain.usecase.SetAnyNetworkTrustedUseCase
import org.kde.kdeconnect.feature.trustednetworks.presentation.TrustedNetworksViewModel
import org.kde.kdeconnect.core.common.preferences.DefaultPreferences
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val trustedNetworksModule = module {
    single<TrustedNetworksRepository> {
        TrustedNetworksRepositoryImpl(DefaultPreferences.get(androidContext()))
    }
    single<WifiNetworkRepository> { WifiNetworkRepositoryImpl(androidContext()) }
    singleOf(::TrustedNetworksPolicy) bind NetworkTrustPolicy::class

    factoryOf(::GetTrustedNetworksUseCase)
    factoryOf(::SetAnyNetworkTrustedUseCase)
    factoryOf(::AddTrustedNetworkUseCase)
    factoryOf(::RemoveTrustedNetworkUseCase)

    viewModelOf(::TrustedNetworksViewModel)
}
