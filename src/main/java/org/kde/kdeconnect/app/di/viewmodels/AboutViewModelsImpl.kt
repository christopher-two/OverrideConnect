/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.app.di.viewmodels

import androidx.compose.runtime.Composable
import org.kde.kdeconnect.feature.about.presentation.AboutViewModels
import org.kde.kdeconnect.feature.about.presentation.about.AboutViewModel
import org.kde.kdeconnect.feature.about.presentation.licenses.LicensesViewModel
import org.koin.compose.viewmodel.koinViewModel

internal object AboutViewModelsImpl : AboutViewModels {

    @Composable
    override fun about(): AboutViewModel = koinViewModel()

    @Composable
    override fun licenses(): LicensesViewModel = koinViewModel()
}
