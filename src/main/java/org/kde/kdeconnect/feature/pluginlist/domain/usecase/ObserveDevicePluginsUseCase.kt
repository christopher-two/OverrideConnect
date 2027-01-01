/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginlist.domain.model.DevicePlugins
import org.kde.kdeconnect.feature.pluginlist.domain.repository.DevicePluginsRepository

class ObserveDevicePluginsUseCase(
    private val devicePluginsRepository: DevicePluginsRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device isn't known. */
    operator fun invoke(deviceId: String): Flow<DevicePlugins?> =
        devicePluginsRepository.observePlugins(deviceId).flowOn(dispatchers.io)
}
