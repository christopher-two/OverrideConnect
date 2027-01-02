/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.BigscreenViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.composetext.ComposeTextViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.DigitizerViewModel
import org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.TouchpadViewModel

/** The ViewModels of these screens, which the app creates. */
interface RemoteInputViewModels {

    @Composable
    fun touchpad(deviceId: String): TouchpadViewModel

    @Composable
    fun composeText(deviceId: String): ComposeTextViewModel

    @Composable
    fun bigscreen(deviceId: String): BigscreenViewModel

    @Composable
    fun digitizer(deviceId: String): DigitizerViewModel
}
