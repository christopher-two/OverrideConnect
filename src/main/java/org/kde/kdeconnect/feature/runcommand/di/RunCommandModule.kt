/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.di

import org.kde.kdeconnect.feature.runcommand.data.repository.CommandShortcutRepositoryImpl
import org.kde.kdeconnect.feature.runcommand.data.repository.CommandWidgetRepositoryImpl
import org.kde.kdeconnect.feature.runcommand.data.repository.RunCommandRepositoryImpl
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandShortcutRepository
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandWidgetRepository
import org.kde.kdeconnect.feature.runcommand.domain.repository.RunCommandRepository
import org.kde.kdeconnect.feature.runcommand.domain.usecase.AssignWidgetDeviceUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.CanPinCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ClearCommandOutputUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ObserveRemoteCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.ObserveWidgetDevicesUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.OpenCommandSetupUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.PinCommandUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.RunCommandFromLinkUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.RunRemoteCommandUseCase
import org.kde.kdeconnect.feature.runcommand.domain.usecase.StopRemoteCommandsUseCase
import org.kde.kdeconnect.feature.runcommand.presentation.commands.RunCommandViewModel
import org.kde.kdeconnect.feature.runcommand.presentation.link.CommandLinkViewModel
import org.kde.kdeconnect.feature.runcommand.presentation.widget.WidgetDeviceViewModel
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetRenderer
import org.kde.kdeconnect.plugins.runcommand.RunCommandWidgetUpdater
import org.kde.kdeconnect.plugins.runcommand.WidgetDevicePreferences
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val runCommandModule = module {
    single { WidgetDevicePreferences(androidContext()) }
    single { RunCommandWidgetRenderer(androidContext(), get(), get()) }
    single { RunCommandWidgetUpdater(androidContext(), get(), get()) }
    single<RunCommandRepository> { RunCommandRepositoryImpl(get()) }
    single<CommandShortcutRepository> { CommandShortcutRepositoryImpl(androidContext(), get()) }
    single<CommandWidgetRepository> { CommandWidgetRepositoryImpl(get(), get(), get()) }

    factoryOf(::ObserveRemoteCommandsUseCase)
    factoryOf(::RunRemoteCommandUseCase)
    factoryOf(::RunCommandFromLinkUseCase)
    factoryOf(::StopRemoteCommandsUseCase)
    factoryOf(::ClearCommandOutputUseCase)
    factoryOf(::OpenCommandSetupUseCase)
    factoryOf(::CanPinCommandsUseCase)
    factoryOf(::PinCommandUseCase)
    factoryOf(::ObserveWidgetDevicesUseCase)
    factoryOf(::AssignWidgetDeviceUseCase)

    viewModelOf(::RunCommandViewModel)
    viewModelOf(::CommandLinkViewModel)
    viewModelOf(::WidgetDeviceViewModel)
}
