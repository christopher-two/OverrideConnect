/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeSettings
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget
import org.kde.kdeconnect.feature.remoteinput.domain.repository.KeystrokeRepository

class FakeKeystrokeRepository(
    private val settings: KeystrokeSettings,
    targets: List<KeystrokeTarget>,
) : KeystrokeRepository {

    val targets = MutableStateFlow(targets)

    override fun getSettings(): KeystrokeSettings = settings

    override fun observeTargets(): Flow<List<KeystrokeTarget>> = targets
}
