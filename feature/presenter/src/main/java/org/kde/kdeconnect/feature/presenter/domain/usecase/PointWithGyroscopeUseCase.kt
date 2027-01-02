/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.common.sensors.Gyroscope
import org.kde.kdeconnect.feature.presenter.domain.repository.PresenterRepository

class PointWithGyroscopeUseCase(
    private val gyroscope: Gyroscope,
    private val presenterRepository: PresenterRepository,
    private val dispatchers: AppDispatchers,
) {
    /**
     * Moves the pointer with the phone until it's cancelled.
     * @param sensitivity from 0 to 100
     */
    suspend operator fun invoke(deviceId: String, sensitivity: Int): Unit = withContext(dispatchers.io) {
        val scale = (sensitivity + MIN_SENSITIVITY) * POINTER_SPEED
        try {
            gyroscope.observe().collect { velocity ->
                presenterRepository.movePointer(deviceId, dx = -velocity.z * scale, dy = -velocity.x * scale)
            }
        } finally {
            presenterRepository.hidePointer(deviceId)
        }
    }

    private companion object {
        /** Even at the lowest sensitivity, the pointer has to move. */
        const val MIN_SENSITIVITY = 10
        const val POINTER_SPEED = 0.0006f
    }
}
