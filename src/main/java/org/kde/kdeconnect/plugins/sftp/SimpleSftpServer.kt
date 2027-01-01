/*
 * SPDX-FileCopyrightText: 2014 Samoilenko Yuri <kinnalru@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import android.content.Context
import android.util.Log
import org.apache.sshd.common.file.FileSystemFactory
import org.apache.sshd.common.keyprovider.KeyPairProvider
import org.apache.sshd.scp.server.ScpCommandFactory
import org.apache.sshd.server.ServerBuilder
import org.apache.sshd.server.SshServer
import org.apache.sshd.sftp.server.SftpSubsystemFactory
import org.kde.kdeconnect.core.security.DeviceKeys
import org.kde.kdeconnect.core.security.SecureRandomStrings
import org.kde.kdeconnect.plugins.sftp.saf.SafFileSystemFactory
import java.io.IOException
import java.nio.file.Path
import java.security.PublicKey

/** The server that the computer browses the phone with. There is only one, for all the devices. */
internal class SimpleSftpServer(private val context: Context, private val deviceKeys: DeviceKeys) {
    private var sshd: SshServer? = null
    private val passwordAuth = SimplePasswordAuthenticator()
    private val nativeFileSystemFactory by lazy { NativeStorageFileSystemFactory() }
    private var safFileSystemFactory = SafFileSystemFactory(context)

    val port: Int
        get() = sshd?.port ?: -1

    val isStarted: Boolean
        get() = sshd?.isStarted == true

    /** Once it's closed it can't be started again, it has to be initialized. */
    val isInitialized: Boolean
        get() = sshd?.isClosed == false

    fun setSafStorageDirs(storageInfoList: List<StorageInfo>) {
        safFileSystemFactory.addRoots(storageInfoList)
    }

    fun setNativeStorageDirs(paths: List<Path>) {
        nativeFileSystemFactory.storageDirs = paths
    }

    fun initialize(deviceKey: PublicKey) {
        SshdEnvironment.prepare()
        sshd = ServerBuilder.builder().fileSystemFactory(createFileSystemFactory()).build().apply {
            // Reuse this device keys for the ssh connection as well
            keyPairProvider = KeyPairProvider.wrap(deviceKeys.keyPair)
            commandFactory = ScpCommandFactory()
            subsystemFactories = listOf(
                SftpSubsystemFactory.Builder().withFileSystemAccessor(MediaStoreFileAccessor(context)).build(),
            )
            publickeyAuthenticator = DeviceKeyAuthenticator(deviceKey)
            passwordAuthenticator = passwordAuth
        }
    }

    private fun createFileSystemFactory(): FileSystemFactory {
        if (NativeStorage.isSupported) return nativeFileSystemFactory
        safFileSystemFactory = SafFileSystemFactory(context)
        return safFileSystemFactory
    }

    fun start(): Boolean {
        val server = checkNotNull(sshd) { "The server isn't initialized" }
        if (server.isStarted) return true

        regeneratePassword()
        val isStarted = PORT_RANGE.any { port -> startAt(server, port) }
        if (!isStarted) {
            Log.e(TAG, "No more ports available")
        }
        return isStarted
    }

    private fun startAt(server: SshServer, port: Int): Boolean = try {
        server.port = port
        server.start()
        true
    } catch (e: IOException) {
        Log.w(TAG, "Failed to start server on port $port, trying next port", e)
        false
    }

    fun stop() {
        try {
            sshd?.stop(true)
        } catch (e: IOException) {
            Log.e(TAG, "Exception while stopping the server", e)
        }
    }

    fun regeneratePassword(): String = SecureRandomStrings.randomString(28).also(passwordAuth::setPassword)

    companion object {
        private const val TAG = "SimpleSftpServer"
        private val PORT_RANGE = 1739..1764
        const val USER: String = "kdeconnect"
    }
}
