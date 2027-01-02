/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import org.apache.sshd.common.file.FileSystemFactory
import org.apache.sshd.common.session.SessionContext
import java.nio.file.FileSystem
import java.nio.file.Path

/** Exposes the files of the phone as they are, with the way to the [storageDirs] always open. */
class NativeStorageFileSystemFactory : FileSystemFactory {

    @Volatile
    var storageDirs: List<Path> = emptyList()
        set(value) {
            field = value.map { it.toAbsolutePath().normalize() }
        }

    override fun getUserHomeDir(session: SessionContext?): Path? = null

    override fun createFileSystem(session: SessionContext?): FileSystem =
        NativeStorageFileSystemProvider { storageDirs }.newFileSystem(Path.of("/"), emptyMap<String, Any>())
}
