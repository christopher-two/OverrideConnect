/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.presentation.about

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.kde.kdeconnect.feature.about.domain.usecase.GetAboutInfoUseCase

class AboutViewModel(getAboutInfo: GetAboutInfoUseCase) : ViewModel() {
    val state: StateFlow<AboutState> = MutableStateFlow(AboutState(getAboutInfo())).asStateFlow()
}
