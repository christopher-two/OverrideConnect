/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.di

import org.kde.kdeconnect.feature.remoteinput.data.repository.DrawingTabletRepositoryImpl
import org.kde.kdeconnect.feature.remoteinput.data.repository.KeystrokeRepositoryImpl
import org.kde.kdeconnect.feature.remoteinput.data.repository.RemoteInputRepositoryImpl
import org.kde.kdeconnect.feature.remoteinput.data.repository.TextDraftRepositoryImpl
import org.kde.kdeconnect.feature.remoteinput.domain.repository.DrawingTabletRepository
import org.kde.kdeconnect.feature.remoteinput.domain.repository.KeystrokeRepository
import org.kde.kdeconnect.feature.remoteinput.domain.repository.RemoteInputRepository
import org.kde.kdeconnect.feature.remoteinput.domain.repository.TextDraftRepository
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.DrawUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.EndDrawingSessionUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.GetKeystrokeSettingsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.GetTextDraftUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.MoveWithGyroscopeUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveDrawingTabletUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveKeystrokeTargetsUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTouchpadUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.ObserveTvRemoteUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SaveTextDraftUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.SendRemoteInputUseCase
import org.kde.kdeconnect.feature.remoteinput.domain.usecase.StartDrawingSessionUseCase
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.BigscreenViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.composetext.ComposeTextViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.DigitizerViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes.SendKeystrokesViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.TouchpadViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val remoteInputModule = module {
    single<RemoteInputRepository> { RemoteInputRepositoryImpl(androidContext(), get()) }
    single<DrawingTabletRepository> { DrawingTabletRepositoryImpl(androidContext(), get()) }
    single<TextDraftRepository> { TextDraftRepositoryImpl(androidContext()) }
    single<KeystrokeRepository> { KeystrokeRepositoryImpl(androidContext(), get()) }

    factoryOf(::ObserveTouchpadUseCase)
    factoryOf(::ObserveTvRemoteUseCase)
    factoryOf(::SendRemoteInputUseCase)
    factoryOf(::MoveWithGyroscopeUseCase)
    factoryOf(::ObserveDrawingTabletUseCase)
    factoryOf(::StartDrawingSessionUseCase)
    factoryOf(::EndDrawingSessionUseCase)
    factoryOf(::DrawUseCase)
    factoryOf(::GetTextDraftUseCase)
    factoryOf(::SaveTextDraftUseCase)
    factoryOf(::GetKeystrokeSettingsUseCase)
    factoryOf(::ObserveKeystrokeTargetsUseCase)

    viewModelOf(::TouchpadViewModel)
    viewModelOf(::ComposeTextViewModel)
    viewModelOf(::BigscreenViewModel)
    viewModelOf(::DigitizerViewModel)
    viewModelOf(::SendKeystrokesViewModel)
}
