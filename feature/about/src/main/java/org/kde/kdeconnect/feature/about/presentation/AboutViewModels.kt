/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.feature.about.presentation.about.AboutViewModel
import org.kde.kdeconnect.feature.about.presentation.licenses.LicensesViewModel

/** The ViewModels of these screens, which the app creates. */
interface AboutViewModels {

    @Composable
    fun about(): AboutViewModel

    @Composable
    fun licenses(): LicensesViewModel
}
