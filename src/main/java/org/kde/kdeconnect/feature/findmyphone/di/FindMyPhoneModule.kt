/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.findmyphone.di

import org.kde.kdeconnect.feature.findmyphone.data.repository.PhoneRingerRepositoryImpl
import org.kde.kdeconnect.feature.findmyphone.domain.repository.PhoneRingerRepository
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.GetSeekerNameUseCase
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.StartRingingUseCase
import org.kde.kdeconnect.feature.findmyphone.domain.usecase.StopRingingUseCase
import org.kde.kdeconnect.feature.findmyphone.presentation.FindMyPhoneViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val findMyPhoneModule = module {
    single<PhoneRingerRepository> { PhoneRingerRepositoryImpl(get()) }

    factoryOf(::GetSeekerNameUseCase)
    factoryOf(::StartRingingUseCase)
    factoryOf(::StopRingingUseCase)

    viewModelOf(::FindMyPhoneViewModel)
}
