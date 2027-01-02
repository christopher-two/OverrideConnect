/*
 * SPDX-FileCopyrightText: 2025 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import org.apache.sshd.common.file.root.RootedDirectoryStream
import org.apache.sshd.common.file.root.RootedFileSystem
import org.apache.sshd.common.file.root.RootedFileSystemProvider
import org.apache.sshd.common.file.root.RootedPath
import java.io.IOException
import java.nio.file.AccessMode
import java.nio.file.DirectoryStream
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributes

/**
 * Exposes the native file system with "/" as root (like [org.apache.sshd.common.file.nativefs.NativeFileSystemFactory]),
 * but works around Android restricting access to the ancestors of the storage volumes (ie: "/", "/storage") from apps.
 * Without this, clients can't navigate from "/" to the storage dirs, and even listing "/storage/emulated/0" fails for some
 * SFPT clients (like WinSCP), because it can't read the attributes of its ".." entry.
 *
 * When accessing an ancestor of the storage dirs fails, we make it look like a readable directory that only contains the path
 * towards the storage dirs. If it doesn't fail (eg: on a rooted phone), the real file system is exposed.
 */
internal class NativeStorageFileSystemProvider(
    private val getStorageDirs: () -> List<Path>,
) : RootedFileSystemProvider() {

    // Returns the native paths of the storageDirs that are strict descendants of [path]
    private fun storageDirsUnder(path: Path): List<Path> {
        // We are rooted at "/", so the rooted and the native paths are the same
        val nativePath = Path.of(path.toAbsolutePath().normalize().toString())
        return getStorageDirs().filter { it.nameCount > nativePath.nameCount && it.startsWith(nativePath) }
    }

    // Returns the path of the first storage dir under path, to borrow its attributes
    private fun firstStorageDirUnder(path: Path): Path? {
        val storageDir = storageDirsUnder(path).firstOrNull() ?: return null
        return path.fileSystem.getPath(storageDir.toString())
    }

    override fun checkAccess(path: Path, vararg modes: AccessMode) {
        try {
            super.checkAccess(path, *modes)
        } catch (e: IOException) {
            if (AccessMode.WRITE in modes || storageDirsUnder(path).isEmpty()) throw e
        }
    }

    override fun <A : BasicFileAttributes> readAttributes(
        path: Path,
        type: Class<A>,
        vararg options: LinkOption
    ): A = try {
        super.readAttributes(path, type, *options)
    } catch (e: IOException) {
        val validPath = firstStorageDirUnder(path) ?: throw e
        super.readAttributes(validPath, type, *options)
    }

    override fun readAttributes(
        path: Path,
        attributes: String,
        vararg options: LinkOption
    ): Map<String, Any> = try {
        super.readAttributes(path, attributes, *options)
    } catch (e: IOException) {
        val validPath = firstStorageDirUnder(path) ?: throw e
        super.readAttributes(validPath, attributes, *options)
    }

    override fun newDirectoryStream(
        dir: Path,
        filter: DirectoryStream.Filter<in Path>
    ): DirectoryStream<Path> = try {
        listFiles(dir as RootedPath, filter)
    } catch (e: IOException) {
        val depth = dir.toAbsolutePath().normalize().nameCount
        val children = storageDirsUnder(dir)
            .map { it.getName(depth).toString() }
            .distinct()
            .map { dir.resolve(it) }
        if (children.isEmpty()) throw e
        PathDirectoryStream { children.filter(filter::accept) }
    }

    // SSHD 2.21 refuses the files whose file system isn't the same object as that of the root. On Android it never is,
    // because the desugared java.nio wraps the one of the system again each time that it's asked for.
    private fun listFiles(dir: RootedPath, filter: DirectoryStream.Filter<in Path>): DirectoryStream<Path> {
        val fileSystem = dir.fileSystem
        val files = Files.newDirectoryStream(findNativePath(dir)) { filter.accept(root(fileSystem, it)) }
        return RootedDirectoryStream(fileSystem, files)
    }

    private fun findNativePath(path: RootedPath): Path = try {
        unroot(path)
    } catch (e: IllegalArgumentException) {
        // What SSHD throws when it doesn't exist or can't be read
        throw NoSuchFileException(path.toString()).apply { initCause(e) }
    }

    // We are rooted at "/", so there is nothing outside to protect
    override fun root(fileSystem: RootedFileSystem, nativePath: Path): Path = fileSystem.getPath(nativePath.toString())
}
