/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.domain.usecase

import kotlinx.coroutines.withContext
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginlist.domain.repository.DevicePluginsRepository

class SetPluginEnabledUseCase(
    private val devicePluginsRepository: DevicePluginsRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend operator fun invoke(deviceId: String, pluginKey: String, isEnabled: Boolean) =
        withContext(dispatchers.io) { devicePluginsRepository.setPluginEnabled(deviceId, pluginKey, isEnabled) }
}
