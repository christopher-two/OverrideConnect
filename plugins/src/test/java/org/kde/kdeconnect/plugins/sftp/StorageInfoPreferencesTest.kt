/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import androidx.core.content.edit
import androidx.core.net.toUri
import io.mockk.every
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.core.testing.MockContext
import org.kde.kdeconnect.core.testing.MockSharedPreference
import org.kde.kdeconnect.plugins.R
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class StorageInfoPreferencesTest {
    private val context = MockContext.create {
        every { getString(R.string.sftp_preference_key_storage_info_list) } returns "storage_info_list"
    }
    private val preferences = MockSharedPreference()
    private val storage = StorageInfoPreferences(context, preferences)

    private val stored = """[{"DisplayName":"Camera","Uri":"content://authority/tree/primary%3ADCIM"}]"""
    private val folders = listOf(StorageInfo("Camera", "content://authority/tree/primary%3ADCIM".toUri()))

    @Test
    fun keepsTheFormatOfThePreferences() {
        storage.write(folders)

        assertEquals(stored, preferences.getString(storage.key, null))
        assertEquals(folders, storage.read())
    }

    @Test
    fun thereAreNoFoldersIfTheyCannotBeRead() {
        assertEquals(emptyList<StorageInfo>(), storage.read())

        preferences.edit { putString(storage.key, "{}") }
        assertEquals(emptyList<StorageInfo>(), storage.read())
    }
}
