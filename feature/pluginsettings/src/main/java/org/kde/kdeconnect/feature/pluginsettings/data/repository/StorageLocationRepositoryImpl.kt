/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.util.Log
import androidx.core.net.toUri
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.kde.kdeconnect.core.common.preferences.observeKeys
import org.kde.kdeconnect.core.device.Device
import org.kde.kdeconnect.core.device.DeviceRepository
import org.kde.kdeconnect.core.device.observeDevice
import org.kde.kdeconnect.core.device.observePluginChanges
import org.kde.kdeconnect.core.protocol.PluginKeys
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageFolder
import org.kde.kdeconnect.feature.pluginsettings.domain.model.StorageLocation
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.StorageLocationRepository
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.plugins.sftp.StorageInfo
import org.kde.kdeconnect.plugins.sftp.StorageInfoPreferences

class StorageLocationRepositoryImpl(
    private val context: Context,
    private val deviceRepository: DeviceRepository,
) : StorageLocationRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observe(deviceId: String): Flow<List<StorageLocation>> = deviceRepository.observeDevice(deviceId)
        .flatMapLatest { it?.observeLocations() ?: flowOf(emptyList()) }
        .distinctUntilChanged()

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun Device.observeLocations(): Flow<List<StorageLocation>> = observePluginChanges().flatMapLatest {
        val plugin = sftpPlugin ?: return@flatMapLatest flowOf(emptyList())
        val stored = StorageInfoPreferences(context, plugin.preferences)
        plugin.preferences.observeKeys(setOf(stored.key)).map {
            stored.read().map { StorageLocation(it.displayName, folderOf(it.uri)) }
        }
    }

    override fun save(deviceId: String, locations: List<StorageLocation>) {
        val device = deviceRepository.getDevice(deviceId) ?: return
        val plugin = device.sftpPlugin ?: return
        StorageInfoPreferences(context, plugin.preferences)
            .write(locations.map { StorageInfo(it.name, it.folder.uri.toUri()) })
        // Whether the plugin can work at all depends on there being any location
        device.launchBackgroundReloadPluginsFromSettings()
    }

    override fun describe(uri: String): StorageLocation {
        val parsedUri = uri.toUri()
        val name = try {
            StorageTreeName.getDisplayName(parsedUri)
        } catch (_: IllegalArgumentException) {
            ""
        } catch (_: NoSuchElementException) {
            ""
        }
        return StorageLocation(name, folderOf(parsedUri))
    }

    override fun keepAccess(folder: StorageFolder) = changeAccess(folder) { uri, flags ->
        context.contentResolver.takePersistableUriPermission(uri, flags)
    }

    override fun releaseAccess(folder: StorageFolder) = changeAccess(folder) { uri, flags ->
        context.contentResolver.releasePersistableUriPermission(uri, flags)
    }

    private fun changeAccess(folder: StorageFolder, change: (Uri, Int) -> Unit) {
        try {
            change(
                folder.uri.toUri(),
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        } catch (e: SecurityException) {
            Log.e("StorageLocations", "The access to a folder can't be changed", e)
        }
    }

    private fun folderOf(uri: Uri): StorageFolder {
        val path = try {
            DocumentsContract.getTreeDocumentId(uri)
        } catch (_: IllegalArgumentException) {
            null
        }
        return StorageFolder(uri.toString(), path ?: uri.toString())
    }

    private val Device.sftpPlugin: Plugin?
        get() = getPluginIncludingWithoutPermissions(PluginKeys.SFTP)
}
