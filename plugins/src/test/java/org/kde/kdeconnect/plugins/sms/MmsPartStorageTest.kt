/*
 * SPDX-FileCopyrightText: 2027 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sms

import android.app.Application
import android.content.ContentResolver
import android.content.Context
import android.content.res.AssetFileDescriptor
import android.os.ParcelFileDescriptor
import io.mockk.every
import io.mockk.mockk
import java.io.FileNotFoundException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class MmsPartStorageTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val contentResolver = mockk<ContentResolver>()
    private val storage = MmsPartStorage(mockk<Context> { every { contentResolver } returns this@MmsPartStorageTest.contentResolver })

    @Test
    fun thePayloadHasTheContentsAndSizeOfTheAttachment() {
        val data = ByteArray(100_000) { it.toByte() }
        val file = tempFolder.newFile().apply { writeBytes(data) }
        every { contentResolver.openAssetFileDescriptor(storage.uriOf(42), "r") } returns AssetFileDescriptor(
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY), 0, AssetFileDescriptor.UNKNOWN_LENGTH,
        )

        storage.openPayload(42)!!.use { payload ->
            assertEquals(data.size.toLong(), payload.payloadSize)
            assertArrayEquals(data, payload.inputStream!!.readBytes())
        }
    }

    @Test
    fun thereIsNoPayloadIfTheAttachmentCannotBeOpened() {
        every { contentResolver.openAssetFileDescriptor(any(), any()) } throws FileNotFoundException()

        assertNull(storage.openPayload(42))
    }
}
