/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.common.sensors.Gyroscope

class CanPointUseCase(private val gyroscope: Gyroscope, private val dispatchers: AppDispatchers) {
    suspend operator fun invoke(): Boolean = withContext(dispatchers.io) { gyroscope.isAvailable }
}
