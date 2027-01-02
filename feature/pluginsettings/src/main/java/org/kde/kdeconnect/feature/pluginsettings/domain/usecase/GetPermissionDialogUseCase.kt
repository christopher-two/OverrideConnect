/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.usecase

import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.plugin.PluginDialogSpec

/** What a plugin says about the permission that it lacks, or null if it has nothing to say. */
class GetPermissionDialogUseCase(private val deviceRepository: DeviceRepository) {

    operator fun invoke(deviceId: String, pluginKey: String, isOptional: Boolean): PluginDialogSpec? {
        val plugin = deviceRepository.getDevice(deviceId)?.getPluginIncludingWithoutPermissions(pluginKey) ?: return null
        return if (isOptional) plugin.optionalPermissionExplanationDialog else plugin.permissionExplanationDialog
    }
}
