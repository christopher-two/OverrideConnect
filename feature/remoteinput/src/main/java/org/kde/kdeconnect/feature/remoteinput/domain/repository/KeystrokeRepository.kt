/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.repository

import kotlinx.coroutines.flow.Flow
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeSettings
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget

interface KeystrokeRepository {

    fun getSettings(): KeystrokeSettings

    /** The devices that are there and take text. */
    fun observeTargets(): Flow<List<KeystrokeTarget>>
}
