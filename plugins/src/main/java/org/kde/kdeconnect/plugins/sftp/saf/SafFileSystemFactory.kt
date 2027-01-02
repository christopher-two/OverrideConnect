/*
 * SPDX-FileCopyrightText: 2018 Erik Duisters <e.duisters1@gmail.com>
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.Context
import org.apache.sshd.common.file.FileSystemFactory
import org.apache.sshd.common.session.SessionContext
import org.kde.kdeconnect.plugins.sftp.StorageInfo
import java.nio.file.FileSystem
import java.nio.file.Path

/** Exposes the folders that the user has chosen with the file picker of Android (Storage Access Framework). */
class SafFileSystemFactory(private val context: Context) : FileSystemFactory {
    private val roots = SafRoots()
    private val provider = SafFileSystemProvider(context, roots)

    fun addRoots(storageInfoList: List<StorageInfo>) = roots.add(storageInfoList)

    override fun createFileSystem(session: SessionContext?): FileSystem = SafFileSystem(provider, roots, context)

    override fun getUserHomeDir(session: SessionContext?): Path? = null
}
