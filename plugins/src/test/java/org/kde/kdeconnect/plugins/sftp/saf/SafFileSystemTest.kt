/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp.saf

import android.Manifest
import android.app.Application
import android.content.ComponentName
import android.content.IntentFilter
import android.content.pm.ProviderInfo
import android.provider.DocumentsContract
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.kde.kdeconnect.plugins.sftp.StorageInfo
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.AccessDeniedException
import java.nio.file.AccessMode
import java.nio.file.FileAlreadyExistsException
import java.nio.file.FileSystem
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.PosixFileAttributes
import java.nio.file.attribute.PosixFilePermissions

/** Runs on Android 10, the last one where the phone is browsed this way. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class SafFileSystemTest {

    @get:Rule
    val storage = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private lateinit var shared: File
    private lateinit var fileSystem: FileSystem

    @Before
    fun shareAFolder() {
        registerProvider()
        shared = storage.newFolder("shared")
        File(shared, "notes.txt").writeText("hello")
        File(shared, "photos").mkdir()
        File(shared, "photos/beach.txt").writeText("sea")

        val folder = DocumentsContract.buildTreeDocumentUri(AUTHORITY, shared.path)
        val factory = SafFileSystemFactory(context)
        factory.addRoots(listOf(StorageInfo("Shared", folder)))
        fileSystem = factory.createFileSystem(null)
    }

    private fun registerProvider() {
        val info = ProviderInfo().apply {
            authority = AUTHORITY
            name = FakeDocumentsAccess::class.java.name
            packageName = context.packageName
            applicationInfo = context.applicationInfo
            exported = true
            grantUriPermissions = true
            readPermission = Manifest.permission.MANAGE_DOCUMENTS
            writePermission = Manifest.permission.MANAGE_DOCUMENTS
        }
        Robolectric.buildContentProvider(FakeDocumentsAccess::class.java).create(info)
        val component = ComponentName(context.packageName, info.name)
        val packageManager = shadowOf(context.packageManager)
        packageManager.addOrUpdateProvider(info)
        packageManager.addIntentFilterForProvider(component, IntentFilter("android.content.action.DOCUMENTS_PROVIDER"))
        shadowOf(context).grantPermissions(Manifest.permission.MANAGE_DOCUMENTS)
    }

    private fun path(path: String): Path = fileSystem.getPath(path)

    private fun list(path: String): List<String> =
        Files.newDirectoryStream(path(path)).use { entries -> entries.map(Path::toString) }

    private fun write(path: String, text: String, vararg options: StandardOpenOption) {
        Files.newByteChannel(path(path), StandardOpenOption.WRITE, *options).use {
            it.write(ByteBuffer.wrap(text.toByteArray()))
        }
    }

    @Test
    fun theRootHasTheSharedFolders() {
        assertEquals(listOf("Shared"), list("/"))
        assertTrue(Files.isDirectory(path("/")))
        assertThrows(AccessDeniedException::class.java) { fileSystem.provider().checkAccess(path("/"), AccessMode.WRITE) }
    }

    @Test
    fun listsAFolder() {
        assertEquals(listOf("Shared/notes.txt", "Shared/photos"), list("/Shared"))
        assertEquals(listOf("Shared/photos/beach.txt"), list("/Shared/photos"))
    }

    @Test
    fun readsTheAttributes() {
        val attributes = Files.readAttributes(path("/Shared/notes.txt"), PosixFileAttributes::class.java)
        assertTrue(attributes.isRegularFile)
        assertFalse(attributes.isDirectory)
        assertEquals(5, attributes.size())
        assertEquals("rw-rw----", PosixFilePermissions.toString(attributes.permissions()))

        val basic = Files.readAttributes(path("/Shared/photos"), "basic:*")
        assertEquals(true, basic["isDirectory"])
        assertEquals(
            setOf(
                "isDirectory", "isRegularFile", "isSymbolicLink", "isOther", "size", "fileKey",
                "lastModifiedTime", "lastAccessTime", "creationTime",
            ),
            basic.keys,
        )
        assertEquals(setOf("owner", "group", "permissions"), Files.readAttributes(path("/"), "posix:*").keys)
    }

    @Test
    fun whatIsNotThereDoesNotExist() {
        assertFalse(Files.exists(path("/Shared/other.txt")))
        assertFalse(Files.exists(path("/Other")))
        assertThrows(NoSuchFileException::class.java) {
            Files.readAttributes(path("/Shared/other.txt"), PosixFileAttributes::class.java)
        }
        assertThrows(NoSuchFileException::class.java) { Files.delete(path("/Shared/other.txt")) }
    }

    @Test
    fun readsAFile() {
        val content = ByteBuffer.allocate(10)
        Files.newByteChannel(path("/Shared/notes.txt"), StandardOpenOption.READ).use { it.read(content) }

        assertEquals("hello", String(content.array(), 0, content.position()))
    }

    @Test
    fun writesAFile() {
        write("/Shared/photos/new.txt", "new", StandardOpenOption.CREATE)
        assertEquals("new", File(shared, "photos/new.txt").readText())

        write("/Shared/notes.txt", "bye", StandardOpenOption.TRUNCATE_EXISTING)
        assertEquals("bye", File(shared, "notes.txt").readText())

        assertThrows(FileAlreadyExistsException::class.java) {
            write("/Shared/notes.txt", "", StandardOpenOption.CREATE_NEW)
        }
    }

    @Test
    fun createsAndDeletesAFolder() {
        Files.createDirectory(path("/Shared/music"))
        assertTrue(File(shared, "music").isDirectory)

        Files.delete(path("/Shared/music"))
        assertFalse(File(shared, "music").exists())

        assertThrows(IOException::class.java) { Files.createDirectory(path("/Music")) }
    }

    @Test
    fun copiesAFile() {
        Files.copy(path("/Shared/notes.txt"), path("/Shared/photos/copy.txt"))

        assertEquals("hello", File(shared, "photos/copy.txt").readText())
        assertTrue(File(shared, "notes.txt").exists())
    }

    @Test
    fun renamesAFile() {
        Files.move(path("/Shared/notes.txt"), path("/Shared/renamed.txt"))

        assertEquals("hello", File(shared, "renamed.txt").readText())
        assertFalse(File(shared, "notes.txt").exists())
    }

    @Test
    fun movesAFileToAnotherFolder() {
        Files.move(path("/Shared/notes.txt"), path("/Shared/photos/notes.txt"))

        assertEquals("hello", File(shared, "photos/notes.txt").readText())
        assertFalse(File(shared, "notes.txt").exists())
    }

    private companion object {
        const val AUTHORITY = "org.kde.kdeconnect.test.documents"
    }
}
