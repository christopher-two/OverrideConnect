/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.settings.domain.model.Appearance

interface AppearanceRepository {

    /** Emits the current appearance and then every change. */
    fun observeAppearance(): Flow<Appearance>

    /** Saves what is different from the current one. */
    fun setAppearance(appearance: Appearance)
}
