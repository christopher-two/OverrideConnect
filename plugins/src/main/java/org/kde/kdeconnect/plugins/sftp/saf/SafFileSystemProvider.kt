/*
 * SPDX-FileCopyrightText: 2024 ShellWen Chen <me@shellwen.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.content.Context
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import org.kde.kdeconnect.plugins.sftp.PathDirectoryStream
import java.io.IOException
import java.net.URI
import java.nio.channels.FileChannel
import java.nio.channels.SeekableByteChannel
import java.nio.file.AccessDeniedException // Not the one of Kotlin, they are different
import java.nio.file.AccessMode
import java.nio.file.CopyOption
import java.nio.file.DirectoryStream
import java.nio.file.FileStore
import java.nio.file.FileSystem
import java.nio.file.LinkOption
import java.nio.file.NoSuchFileException // Not the one of Kotlin, they are different
import java.nio.file.OpenOption
import java.nio.file.Path
import java.nio.file.attribute.BasicFileAttributeView
import java.nio.file.attribute.BasicFileAttributes
import java.nio.file.attribute.FileAttribute
import java.nio.file.attribute.FileAttributeView
import java.nio.file.attribute.PosixFileAttributeView
import java.nio.file.attribute.PosixFileAttributes
import java.nio.file.spi.FileSystemProvider

internal class SafFileSystemProvider(
    private val context: Context,
    private val roots: SafRoots,
) : FileSystemProvider() {
    private val fileOpener = SafFileOpener(context)
    private val fileMover = SafFileMover(context, fileOpener)

    override fun getScheme(): String = "saf"

    // SSHD Core does not use these methods

    override fun newFileSystem(uri: URI, env: MutableMap<String, *>?): FileSystem =
        throw UnsupportedOperationException("newFileSystem($uri)")

    override fun getFileSystem(uri: URI): FileSystem = throw UnsupportedOperationException("getFileSystem($uri)")

    override fun getPath(uri: URI): Path = throw UnsupportedOperationException("getPath($uri)")

    override fun newByteChannel(
        path: Path,
        options: Set<OpenOption>,
        vararg attributes: FileAttribute<*>,
    ): SeekableByteChannel = newFileChannel(path, options, *attributes)

    /** The [attributes] are ignored, because SAF doesn't let them be changed. */
    override fun newFileChannel(
        path: Path,
        options: Set<OpenOption>,
        vararg attributes: FileAttribute<*>,
    ): FileChannel {
        check(path is SafPath)
        check(!path.isRoot())
        return fileOpener.open(path, options)
    }

    override fun newDirectoryStream(
        dir: Path,
        filter: DirectoryStream.Filter<in Path>,
    ): DirectoryStream<Path> {
        check(dir is SafPath)
        return PathDirectoryStream {
            val children = if (dir.isRoot()) listRoots(dir) else listFiles(dir)
            children.filter(filter::accept)
        }
    }

    private fun listRoots(root: SafPath): List<SafPath> =
        roots.folders.map { (name, uri) -> SafPath(root.fileSystem, uri, null, listOf(name)) }

    private fun listFiles(folder: SafPath): List<SafPath> =
        folder.requireDocumentFile(context).listFiles()
            .filterNot { it.uri.path?.endsWith(".android_secure") == true }
            .mapNotNull { file ->
                file.name?.let { SafPath(folder.fileSystem, file.uri, null, folder.getNames() + it) }
            }

    override fun createDirectory(dir: Path, vararg attributes: FileAttribute<*>) {
        check(dir is SafPath)
        if (dir.isRoot()) {
            throw IOException("Cannot create root directory")
        }
        val parent = dir.parent?.getDocumentFile(context) ?: throw IOException("Parent directory does not exist")
        parent.createDirectory(dir.getNames().last()) ?: throw IOException("Failed to create $dir")
    }

    override fun delete(path: Path) {
        check(path is SafPath)
        if (!path.requireDocumentFile(context).delete()) {
            throw IOException("Failed to delete $path")
        }
    }

    override fun copy(source: Path, target: Path, vararg options: CopyOption) {
        check(source is SafPath)
        check(target is SafPath)
        fileMover.copy(source, target)
    }

    override fun move(source: Path, target: Path, vararg options: CopyOption) {
        check(source is SafPath)
        check(target is SafPath)
        fileMover.move(source, target)
    }

    override fun isSameFile(path1: Path, path2: Path): Boolean {
        check(path1 is SafPath)
        check(path2 is SafPath)
        return path1.root == path2.root && path1.getNames() == path2.getNames() && path1.safUri == path2.safUri
    }

    override fun isHidden(path: Path): Boolean {
        check(path is SafPath)
        return !path.isRoot() && path.getNames().last().startsWith(".")
    }

    /** SAF does not support file store */
    override fun getFileStore(path: Path): FileStore? = null

    override fun checkAccess(path: Path, vararg modes: AccessMode) {
        check(path is SafPath)
        if (path.isRoot()) {
            // Root is always readable, and never writable nor executable
            if (modes.any { it != AccessMode.READ }) throw AccessDeniedException("/")
            return
        }
        val documentFile = path.requireDocumentFile(context)
        if (!documentFile.exists()) throw NoSuchFileException(documentFile.uri.toString())
        if (!modes.all { documentFile.allows(it) }) throw AccessDeniedException(documentFile.uri.toString())
    }

    private fun DocumentFile.allows(mode: AccessMode): Boolean = when (mode) {
        AccessMode.READ -> canRead()
        AccessMode.WRITE -> canWrite()
        AccessMode.EXECUTE -> false // SAF files is not executable
    }

    override fun <V : FileAttributeView> getFileAttributeView(
        path: Path,
        type: Class<V>,
        vararg options: LinkOption?,
    ): V? {
        check(path is SafPath)
        val view = when (type) {
            BasicFileAttributeView::class.java ->
                if (path.isRoot()) RootBasicFileAttributeView else SafBasicFileAttributeView(path) { attributesOf(path) }
            PosixFileAttributeView::class.java ->
                if (path.isRoot()) RootPosixFileAttributeView else SafPosixFileAttributeView(path) { attributesOf(path) }
            else -> {
                Log.w(TAG, "getFileAttributeView($path)[${type.simpleName}] is not supported")
                return null
            }
        }
        return type.cast(view)
    }

    override fun <A : BasicFileAttributes> readAttributes(
        path: Path,
        type: Class<A>,
        vararg options: LinkOption?,
    ): A {
        check(path is SafPath)
        if (!type.isAssignableFrom(PosixFileAttributes::class.java)) {
            throw UnsupportedOperationException("readAttributes($path)[${type.simpleName}]")
        }
        return checkNotNull(type.cast(attributesOf(path)))
    }

    override fun readAttributes(
        path: Path,
        attributes: String,
        vararg options: LinkOption?,
    ): Map<String, Any?> {
        check(path is SafPath)
        return attributesOf(path).toMap(view = attributes.substringBefore(':'))
            ?: throw UnsupportedOperationException("readAttributes($path, $attributes)")
    }

    private fun attributesOf(path: SafPath): PosixFileAttributes =
        if (path.isRoot()) RootFileAttributes else SafFileAttributes(path.requireDocumentFile(context))

    override fun setAttribute(
        path: Path,
        attribute: String,
        value: Any?,
        vararg options: LinkOption?,
    ) {
        if (attribute in READ_ONLY_TIMES) {
            throw UnsupportedOperationException("$attribute is read-only")
        }
        // We can't throw an exception here because the SSHD server will crash
        Log.w(TAG, "Setting $attribute of $path is not supported")
    }

    private companion object {
        const val TAG = "SafFileSystemProvider"
        val READ_ONLY_TIMES = setOf("basic:lastModifiedTime", "basic:lastAccessTime", "basic:creationTime")
    }
}
