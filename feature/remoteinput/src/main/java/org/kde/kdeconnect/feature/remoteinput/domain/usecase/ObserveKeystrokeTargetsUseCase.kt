/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget
import org.kde.kdeconnect.feature.remoteinput.domain.repository.KeystrokeRepository

class ObserveKeystrokeTargetsUseCase(
    private val keystrokeRepository: KeystrokeRepository,
    private val dispatchers: AppDispatchers,
) {
    operator fun invoke(): Flow<List<KeystrokeTarget>> =
        keystrokeRepository.observeTargets().distinctUntilChanged().flowOn(dispatchers.io)
}
