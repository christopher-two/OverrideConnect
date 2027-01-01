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
import org.kde.kdeconnect.feature.remoteinput.domain.model.DrawingTablet
import org.kde.kdeconnect.feature.remoteinput.domain.repository.DrawingTabletRepository

class ObserveDrawingTabletUseCase(
    private val drawingTabletRepository: DrawingTabletRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device is gone or can't be drawn on. */
    operator fun invoke(deviceId: String): Flow<DrawingTablet?> =
        drawingTabletRepository.observeTablet(deviceId).distinctUntilChanged().flowOn(dispatchers.io)
}
