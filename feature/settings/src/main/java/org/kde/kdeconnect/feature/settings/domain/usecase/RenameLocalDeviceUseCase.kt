/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.core.device.LocalDeviceRepository

class RenameLocalDeviceUseCase(
    private val localDeviceRepository: LocalDeviceRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Returns false if the name isn't valid. */
    suspend operator fun invoke(name: String): Boolean = withContext(dispatchers.io) {
        val isValid = name.isNotBlank()
        if (isValid) localDeviceRepository.setName(name)
        isValid
    }
}
