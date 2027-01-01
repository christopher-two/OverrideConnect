/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.presenter.domain.model.Presentation
import org.kde.kdeconnect.feature.presenter.domain.repository.PresenterRepository

class ObservePresentationUseCase(
    private val presenterRepository: PresenterRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device is gone or can't show slides. */
    operator fun invoke(deviceId: String): Flow<Presentation?> =
        presenterRepository.observePresentation(deviceId).distinctUntilChanged().flowOn(dispatchers.io)
}
