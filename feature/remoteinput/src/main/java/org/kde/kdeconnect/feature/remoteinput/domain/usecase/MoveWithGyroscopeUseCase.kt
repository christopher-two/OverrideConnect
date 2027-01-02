/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.usecase

import kotlin.math.abs
import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.common.sensors.Gyroscope
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput
import org.kde.kdeconnect.feature.remoteinput.domain.repository.RemoteInputRepository

class MoveWithGyroscopeUseCase(
    private val gyroscope: Gyroscope,
    private val remoteInputRepository: RemoteInputRepository,
    private val dispatchers: AppDispatchers,
) {
    /**
     * Moves the pointer with the phone until it's cancelled.
     * @param sensitivity from 0 to 100
     */
    suspend operator fun invoke(deviceId: String, sensitivity: Int) = withContext(dispatchers.io) {
        val scale = sensitivity / 100f
        gyroscope.observe().collect { velocity ->
            val dx = pointerDelta(-velocity.z, scale)
            val dy = pointerDelta(-velocity.x, scale)
            if (dx != 0f || dy != 0f) remoteInputRepository.send(deviceId, RemoteInput.Move(dx, dy))
        }
    }

    private fun pointerDelta(velocity: Float, scale: Float): Float {
        val delta = velocity * POINTER_SPEED * scale
        // A hand is never still
        return if (abs(delta) < HAND_TREMOR) 0f else delta * scale
    }

    private companion object {
        const val POINTER_SPEED = 70f
        const val HAND_TREMOR = 0.25f
    }
}
