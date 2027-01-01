/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.content.SharedPreferences
import android.content.SharedPreferences.OnSharedPreferenceChangeListener
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.core.content.getSystemService
import org.kde.kdeconnect.core.device.protocol.NetworkPacket
import org.kde.kdeconnect.core.connection.getLocalIpAddress
import org.kde.kdeconnect.core.device.plugin.Plugin
import org.kde.kdeconnect.core.device.plugin.PluginDialogSpec
import org.kde.kdeconnect.core.device.plugin.LoadablePlugin
import org.kde.kdeconnect.core.device.plugin.SettingsScope
import org.kde.kdeconnect_tp.BuildConfig
import org.kde.kdeconnect_tp.R
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.nio.file.Path

@LoadablePlugin
class SftpPlugin : Plugin(), OnSharedPreferenceChangeListener, KoinComponent {
    private val server: SimpleSftpServer by inject()

    private val sharedStorage: StorageInfoPreferences
        get() = StorageInfoPreferences(context, preferences)

    override val displayName: String
        get() = context.resources.getString(R.string.pref_plugin_sftp)

    override val description: String
        get() = context.resources.getString(R.string.pref_plugin_sftp_desc)

    override fun checkRequiredPermissions(): Boolean {
        return if (NativeStorage.isSupported) {
            Environment.isExternalStorageManager()
        } else {
            sharedStorage.read().isNotEmpty()
        }
    }

    override val permissionExplanationDialog: PluginDialogSpec
        get() = if (NativeStorage.isSupported) {
            PluginDialogSpec(
                title = displayName,
                messageRes = R.string.sftp_manage_storage_permission_explanation,
                positiveButtonRes = R.string.open_settings,
                negativeButtonRes = R.string.cancel,
                intentAction = Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                intentUri = "package:${BuildConfig.APPLICATION_ID}",
                reloadPluginsOnResult = true,
            )
        } else {
            PluginDialogSpec(
                title = displayName,
                messageRes = R.string.sftp_saf_permission_explanation,
                positiveButtonRes = R.string.ok,
                negativeButtonRes = R.string.cancel,
                openPluginSettings = true,
            )
        }

    override fun onCreate() {
        device.sendPacket(NetworkPacket(PACKET_TYPE_SFTP).apply {
            this["serverRunning"] = false
        })
    }

    override fun onDestroy() {
        server.stop()
        preferences.unregisterOnSharedPreferenceChangeListener(this)
    }

    override fun loadPluginWhenRequiredPermissionsMissing() = true

    override fun onPacketReceived(np: NetworkPacket): Boolean {
        if (!np.getBoolean("startBrowsing")) return false
        startBrowsing()
        return true
    }

    private fun startBrowsing() {
        if (!checkRequiredPermissions()) {
            sendError(R.string.sftp_missing_permission_error)
            return
        }

        // The server is the same one for all the devices
        synchronized(server) {
            if (!server.isInitialized) {
                server.initialize(device.certificate.publicKey)
            }
            val folders = if (NativeStorage.isSupported) shareNativeStorage() else shareSafStorage()
            val localIp = getLocalIpAddress()?.hostAddress
            when {
                folders.isEmpty() -> sendError(R.string.sftp_no_storage_locations_configured)
                localIp == null -> sendError(R.string.sftp_could_not_determine_ip)
                server.start() -> {
                    preferences.registerOnSharedPreferenceChangeListener(this)
                    sendAccess(localIp, folders)
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun shareNativeStorage(): List<SharedFolder> {
        val volumes = context.getSystemService<StorageManager>()?.storageVolumes.orEmpty()
        val folders = volumes.mapNotNull { volume ->
            volume.directory?.let { SharedFolder(it.path, volume.getDescription(context)) }
        }
        server.setNativeStorageDirs(folders.map { Path.of(it.path) })
        return folders
    }

    private fun shareSafStorage(): List<SharedFolder> {
        val storage = sharedStorage.read().sortedBy(StorageInfo::uri)
        server.setSafStorageDirs(storage.withoutChildren())
        return storage.toSharedFolders()
    }

    private fun sendError(@StringRes message: Int) {
        device.sendPacket(NetworkPacket(PACKET_TYPE_SFTP).apply {
            this["errorMessage"] = context.getString(message)
        })
    }

    private fun sendAccess(localIp: String, folders: List<SharedFolder>) {
        device.sendPacket(NetworkPacket(PACKET_TYPE_SFTP).apply {
            this["ip"] = localIp
            this["port"] = server.port
            this["user"] = SimpleSftpServer.USER
            this["password"] = server.regeneratePassword()
            // Kept for compatibility, in case "multiPaths" is not possible or the other end does not support it
            this["path"] = folders.singleOrNull()?.path ?: "/"
            this["multiPaths"] = folders.map(SharedFolder::path)
            this["pathNames"] = folders.map(SharedFolder::name)
        })
    }

    override val supportedPacketTypes: Array<String> = arrayOf(PACKET_TYPE_SFTP_REQUEST)

    override val outgoingPacketTypes: Array<String> = arrayOf(PACKET_TYPE_SFTP)

    override val hasSettings: Boolean = !NativeStorage.isSupported

    override val settingsScope = SettingsScope.PER_DEVICE

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences, key: String?) {
        if (key != sharedStorage.key) return
        launchInBackground(::restartServer)
    }

    private fun restartServer() {
        synchronized(server) {
            if (!server.isStarted) return
            server.stop()
            startBrowsing()
        }
    }

    companion object {
        private const val PACKET_TYPE_SFTP = "kdeconnect.sftp"
        private const val PACKET_TYPE_SFTP_REQUEST = "kdeconnect.sftp.request"
    }
}
