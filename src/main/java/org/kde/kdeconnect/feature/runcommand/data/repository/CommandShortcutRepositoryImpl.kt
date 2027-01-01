/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.runcommand.data.repository

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.core.net.toUri
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.feature.runcommand.domain.commandLink
import org.kde.kdeconnect.feature.runcommand.domain.model.RemoteCommand
import org.kde.kdeconnect.feature.runcommand.domain.repository.CommandShortcutRepository

class CommandShortcutRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
) : CommandShortcutRepository {

    override val isSupported: Boolean
        get() = ShortcutManagerCompat.isRequestPinShortcutSupported(context)

    override fun pin(deviceId: String, command: RemoteCommand) {
        val device = deviceRepository.getDevice(deviceId) ?: return
        val intent = Intent(Intent.ACTION_VIEW, commandLink(deviceId, command.key).toUri())
            .setPackage(context.packageName)
        val shortcut = ShortcutInfoCompat.Builder(context, "runcommand-$deviceId-${command.key}")
            .setIntent(intent)
            .setIcon(IconCompat.createWithResource(context, device.deviceType.toShortcutDrawableId()))
            .setShortLabel(command.name)
            .build()
        ShortcutManagerCompat.requestPinShortcut(context, shortcut, null)
    }
}
