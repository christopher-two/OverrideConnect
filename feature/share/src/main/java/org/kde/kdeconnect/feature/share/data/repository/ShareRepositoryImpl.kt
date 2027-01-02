/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.data.repository

import android.content.Context
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.net.toUri
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.getPlugin
import org.kde.kdeconnect.core.device.observeDevicesAndPlugins
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.share.domain.model.ShareResult
import org.kde.kdeconnect.feature.share.domain.model.ShareTarget
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.kde.kdeconnect.feature.share.domain.repository.ShareRepository
import org.kde.kdeconnect.plugins.share.PendingUrls
import org.kde.kdeconnect.plugins.share.SharePlugin

class ShareRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
    private val pendingUrls: PendingUrls,
) : ShareRepository {

    override fun observeTargets(): Flow<List<ShareTarget>> =
        deviceRepository.observeDevicesAndPlugins().map(::targetsAmong)

    private fun targetsAmong(devices: List<Device>): List<ShareTarget> = devices
        .filter { it.isPaired && it.isPluginEnabled(PluginKeys.SHARE) }
        .map { ShareTarget(id = it.deviceId, name = it.name, type = it.deviceType, isReachable = it.isReachable) }

    override fun share(deviceId: String, content: SharedContent): ShareResult {
        val device = deviceRepository.getDevice(deviceId)
        val plugin = device?.getPlugin<SharePlugin>()
        return when {
            device == null -> ShareResult.UnknownDevice
            !device.isReachable && content is SharedContent.Links -> {
                pendingUrls.add(deviceId, content.urls)
                ShareResult.SavedForLater
            }
            !device.isReachable -> ShareResult.NotReachable
            plugin == null -> ShareResult.PluginDisabled
            else -> {
                plugin.send(content)
                ShareResult.Sent
            }
        }
    }

    private fun SharePlugin.send(content: SharedContent) = when (content) {
        is SharedContent.Links -> sendUrls(content.urls)
        is SharedContent.Files -> sendFiles(content.uris.map(String::toUri))
        is SharedContent.Text -> sendText(content.text)
    }

    override fun getFileName(uri: String): String? = try {
        context.contentResolver.query(uri.toUri(), arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    } catch (e: SecurityException) {
        Log.w(TAG, "The app that shares the file doesn't let us read its name", e)
        null
    } catch (e: IllegalArgumentException) {
        Log.w(TAG, "The app that shares the file doesn't know its name", e)
        null
    }

    private companion object {
        const val TAG = "ShareRepository"
    }
}
