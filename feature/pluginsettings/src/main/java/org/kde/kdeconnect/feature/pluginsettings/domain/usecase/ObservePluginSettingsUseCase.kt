/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import org.kde.kdeconnect.core.common.dispatchers.AppDispatchers
import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSettings
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.PluginSettingsRepository

class ObservePluginSettingsUseCase(
    private val pluginSettingsRepository: PluginSettingsRepository,
    private val dispatchers: AppDispatchers,
) {
    /** Emits null if the device isn't known. */
    operator fun invoke(deviceId: String, pluginKey: String): Flow<PluginSettings?> =
        pluginSettingsRepository.observe(deviceId, pluginKey).flowOn(dispatchers.io)
}
