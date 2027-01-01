/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.di

import org.kde.kdeconnect.feature.presenter.data.repository.PresenterRepositoryImpl
import org.kde.kdeconnect.feature.presenter.domain.repository.PresenterRepository
import org.kde.kdeconnect.feature.presenter.domain.usecase.CanPointUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.ObservePresentationUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.PointWithGyroscopeUseCase
import org.kde.kdeconnect.feature.presenter.domain.usecase.PressPresenterKeyUseCase
import org.kde.kdeconnect.feature.presenter.presentation.PresenterViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val presenterModule = module {
    single<PresenterRepository> { PresenterRepositoryImpl(androidContext(), get()) }

    factoryOf(::ObservePresentationUseCase)
    factoryOf(::PressPresenterKeyUseCase)
    factoryOf(::CanPointUseCase)
    factoryOf(::PointWithGyroscopeUseCase)

    viewModelOf(::PresenterViewModel)
}
