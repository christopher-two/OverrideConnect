/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.di

import org.kde.kdeconnect.feature.share.data.repository.ShareRepositoryImpl
import org.kde.kdeconnect.feature.share.domain.repository.ShareRepository
import org.kde.kdeconnect.feature.share.domain.usecase.GetSharedFileNameUseCase
import org.kde.kdeconnect.feature.share.domain.usecase.ObserveShareTargetsUseCase
import org.kde.kdeconnect.feature.share.domain.usecase.ShareContentUseCase
import org.kde.kdeconnect.feature.share.presentation.ShareViewModel
import org.kde.kdeconnect.feature.share.presentation.sendfiles.SendFilesViewModel
import org.kde.kdeconnect.plugins.share.PendingUrls
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val shareModule = module {
    single { PendingUrls(androidContext()) }
    single<ShareRepository> { ShareRepositoryImpl(androidContext(), get(), get()) }

    factoryOf(::ObserveShareTargetsUseCase)
    factoryOf(::ShareContentUseCase)
    factoryOf(::GetSharedFileNameUseCase)

    // viewModelOf doesn't take the device that is missing when the user hasn't chosen one yet
    viewModel { parameters ->
        ShareViewModel(
            content = parameters[0],
            chosenDeviceId = parameters[1],
            savedStateHandle = get(),
            observeShareTargets = get(),
            shareContent = get(),
            getSharedFileName = get(),
            refreshConnections = get(),
        )
    }
    viewModelOf(::SendFilesViewModel)
}
