/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import org.kde.kdeconnect.core.device.DeviceRepository

/** Loads again the plugins of every device, as what they are allowed to do has changed. */
class ReloadPluginsUseCase(private val deviceRepository: DeviceRepository) {

    suspend operator fun invoke() = deviceRepository.reloadAllPlugins()
}
