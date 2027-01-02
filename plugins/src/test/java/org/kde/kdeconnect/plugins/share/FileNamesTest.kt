/*
 * SPDX-FileCopyrightText: 2024 TPJ Schikhof <kde@schikhof.eu>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.share

import androidx.documentfile.provider.DocumentFile
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert
import org.junit.Test
import java.nio.file.Files

class FileNamesTest {

    @Test
    fun findFreeNames() {
        val temporaryTestFolder = Files.createTempDirectory("kde_connect_file_unit_test")
        val folder = DocumentFile.fromFile(temporaryTestFolder.toFile())

        val baseName = "example_file"
        val extension = "txt"
        val fileName = "$baseName.$extension"

        val firstFile = temporaryTestFolder.resolve(fileName).toFile()
        val secondFile = temporaryTestFolder.resolve("$baseName (1).$extension").toFile()
        val thirdFile = temporaryTestFolder.resolve("$baseName (2).$extension").toFile()

        firstFile.delete()
        secondFile.delete()
        thirdFile.delete()

        firstFile.deleteOnExit()
        secondFile.deleteOnExit()
        thirdFile.deleteOnExit()

        val result1 = FileNames.findFreeNames(folder, fileName).first()
        Assert.assertEquals(fileName, result1)

        firstFile.createNewFile()
        val result2 = FileNames.findFreeNames(folder, fileName).first()
        Assert.assertEquals("$baseName (1).$extension", result2)

        secondFile.createNewFile()
        val result3 = FileNames.findFreeNames(folder, fileName).first()
        Assert.assertEquals("$baseName (2).$extension", result3)

        thirdFile.createNewFile()
        val result4 = FileNames.findFreeNames(folder, fileName).first()
        Assert.assertEquals("$baseName (3).$extension", result4)

        val invalidCharsFileName1 = "test%cfile%cname%c.txt".format(0x00, 0x1F, 0x7F)
        val result5 = FileNames.findFreeNames(folder, invalidCharsFileName1).first()
        Assert.assertTrue(result5.startsWith("test_file_name_"))
        Assert.assertTrue(result5.endsWith(".txt"))

        val invalidCharsFileName2 = "test:file|name.txt"
        val result6 = FileNames.findFreeNames(folder, invalidCharsFileName2).first()
        Assert.assertTrue(result6.startsWith("test_file_name"))
        Assert.assertTrue(result6.endsWith(".txt"))

        val longFileName = (0..300).joinToString("") { "A" } + ".txt"
        val result7 = FileNames.findFreeNames(folder, longFileName).first()
        Assert.assertTrue(result7.length <= 255)
    }

    /** Like the downloads of Android: [taken] are there, but it only says so when creating one with the same name. */
    private fun folderWithHidden(vararg taken: String) = mockk<DocumentFile> {
        every { listFiles() } returns emptyArray()
        every { createFile(any(), any()) } answers {
            val newName = secondArg<String>()
            if (taken.any { it.equals(newName, ignoreCase = true) }) null else mockk { every { name } returns newName }
        }
    }

    @Test
    fun aNameTakenByAnotherAppGetsANumber() {
        val folder = folderWithHidden("photo.jpg", "photo (1).jpg")
        Assert.assertEquals("photo (2).jpg", FileNames.createFile(folder, "photo.jpg")?.name)
        Assert.assertEquals("other.jpg", FileNames.createFile(folder, "other.jpg")?.name)
    }

    @Test
    fun aNameThatOnlyDiffersInTheCaseGetsANumber() {
        Assert.assertEquals("photo (1).jpg", FileNames.createFile(folderWithHidden("Photo.JPG"), "photo.jpg")?.name)
    }

    @Test
    fun aFolderThatCannotBeWrittenIsGivenUp() {
        val folder = mockk<DocumentFile> {
            every { listFiles() } returns emptyArray()
            every { createFile(any(), any()) } returns null
        }
        Assert.assertNull(FileNames.createFile(folder, "photo.jpg"))
    }
}
