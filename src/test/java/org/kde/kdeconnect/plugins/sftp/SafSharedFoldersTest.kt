/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.sftp

import androidx.core.net.toUri
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SafSharedFoldersTest {
    private fun folder(name: String, document: String) =
        StorageInfo(name, "content://authority/tree/$document".toUri())

    private val storage = listOf(
        folder("Card", "1A2B%3A"),
        folder("Music of the card", "1A2B%3AMusic"),
        folder("Camera", "primary%3ADCIM"),
        folder("Download", "primary%3ADownload"),
    )

    @Test
    fun theFoldersInsideAnotherAreReachedThroughIt() {
        assertEquals(
            listOf(
                SharedFolder("/Card", "Card"),
                SharedFolder("/Card/Music", "Music of the card"),
                SharedFolder("/Camera", "Camera"),
                SharedFolder("/Download", "Download"),
            ),
            storage.toSharedFolders(),
        )
    }

    @Test
    fun onlyTheOthersAreAtTheRoot() {
        assertEquals(listOf("Card", "Camera", "Download"), storage.withoutChildren().map(StorageInfo::displayName))
    }
}
