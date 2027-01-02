/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.feature

import org.kde.kdeconnect.feature.about.data.repository.AboutRepositoryImpl
import org.kde.kdeconnect.feature.about.domain.repository.AboutRepository
import org.kde.kdeconnect.feature.about.domain.usecase.GetAboutInfoUseCase
import org.kde.kdeconnect.feature.about.domain.usecase.GetLicensesUseCase
import org.kde.kdeconnect.feature.about.presentation.about.AboutViewModel
import org.kde.kdeconnect.feature.about.presentation.licenses.LicensesViewModel
import org.kde.kdeconnect_tp.BuildConfig
import org.kde.kdeconnect_tp.R
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val aboutModule = module {
    single<AboutRepository> {
        AboutRepositoryImpl(androidContext(), BuildConfig.VERSION_NAME, hasFilmCatalog, R.raw.license)
    }

    factoryOf(::GetAboutInfoUseCase)
    factoryOf(::GetLicensesUseCase)

    viewModelOf(::AboutViewModel)
    viewModelOf(::LicensesViewModel)
}
