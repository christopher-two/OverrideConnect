/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import io.mockk.every
import io.mockk.mockk
import org.apache.sshd.common.file.root.RootedFileSystem
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException
import java.nio.file.AccessMode
import java.nio.file.FileSystem
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path

class NativeStorageFileSystemFactoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var parent: File
    private lateinit var storage: File

    @Before
    fun hideTheParent() {
        parent = folder.newFolder("storage")
        storage = File(parent, "emulated/0").apply { mkdirs() }
        File(parent, "secret").mkdir()
        File(storage, "photo.jpg").writeText("photo")
        // As Android does: what is inside can be reached, but it can't be listed
        parent.setReadable(false)
        assumeFalse("The user that runs the tests can read everything", parent.canRead())
    }

    @After
    fun showTheParent() {
        parent.setReadable(true)
    }

    private fun list(storageDirs: List<Path>, path: File): List<String> {
        val factory = NativeStorageFileSystemFactory()
        factory.storageDirs = storageDirs
        val fileSystem = factory.createFileSystem(null)
        return Files.newDirectoryStream(fileSystem.getPath(path.path)).use { it.map(Path::toString) }
    }

    @Test
    fun theParentsOnlyHaveTheWayToTheStorage() {
        assertEquals(listOf("${parent.path}/emulated"), list(listOf(storage.toPath()), parent))
        assertEquals(listOf("${storage.path}/photo.jpg"), list(listOf(storage.toPath()), storage))
    }

    @Test
    fun whatIsNotOnTheWayStaysHidden() {
        assertThrows(IOException::class.java) { list(emptyList(), parent) }
    }

    @Test
    fun theParentsCanBeReadButNotWritten() {
        val factory = NativeStorageFileSystemFactory()
        factory.storageDirs = listOf(storage.toPath())
        val path = factory.createFileSystem(null).getPath(parent.path)
        path.fileSystem.provider().checkAccess(path, AccessMode.READ)
        assertTrue(Files.isDirectory(path))
        parent.setWritable(false)
        try {
            assertThrows(IOException::class.java) { path.fileSystem.provider().checkAccess(path, AccessMode.WRITE) }
        } finally {
            parent.setWritable(true)
        }
    }

    @Test
    fun filesAreListedAlthoughTheirFileSystemIsNotTheSameObject() {
        // As on Android, where java.nio wraps the file system of the phone again each time
        val anotherObject = mockk<FileSystem> {
            every { separator } returns "/"
            every { getPath(any(), *anyVararg()) } answers { Path.of(firstArg(), *secondArg<Array<String>>()) }
        }
        val provider = NativeStorageFileSystemProvider { listOf(storage.toPath()) }
        val fileSystem = object : RootedFileSystem(provider, Path.of("/"), emptyMap<String, Any>()) {
            override fun getRootFileSystem(): FileSystem = anotherObject
        }

        val files = Files.newDirectoryStream(fileSystem.getPath(storage.path)).use { it.toList() }

        assertEquals(listOf(fileSystem.getPath("${storage.path}/photo.jpg")), files)
    }

    @Test
    fun aFolderThatIsNotThereCannotBeListed() {
        val missing = File(storage, "missing")
        assertThrows(NoSuchFileException::class.java) { list(listOf(storage.toPath()), missing) }
    }
}
