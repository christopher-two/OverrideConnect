/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.settings.domain.model.Appearance
import org.kde.kdeconnect.feature.settings.domain.repository.AppearanceRepository

class FakeAppearanceRepository(appearance: Appearance) : AppearanceRepository {

    private val appearance = MutableStateFlow(appearance)

    override fun observeAppearance(): Flow<Appearance> = appearance

    override fun setAppearance(appearance: Appearance) {
        this.appearance.value = appearance
    }
}
