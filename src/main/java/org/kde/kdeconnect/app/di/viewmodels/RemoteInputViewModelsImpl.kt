/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.viewmodels

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.feature.remoteinput.presentation.RemoteInputViewModels
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.BigscreenViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.composetext.ComposeTextViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.DigitizerViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.TouchpadViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal object RemoteInputViewModelsImpl : RemoteInputViewModels {

    @Composable
    override fun touchpad(deviceId: String): TouchpadViewModel = koinViewModel { parametersOf(deviceId) }

    @Composable
    override fun composeText(deviceId: String): ComposeTextViewModel = koinViewModel { parametersOf(deviceId) }

    @Composable
    override fun bigscreen(deviceId: String): BigscreenViewModel = koinViewModel { parametersOf(deviceId) }

    @Composable
    override fun digitizer(deviceId: String): DigitizerViewModel = koinViewModel { parametersOf(deviceId) }
}
