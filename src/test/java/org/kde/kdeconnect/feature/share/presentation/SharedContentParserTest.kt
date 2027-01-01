/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import android.app.Application
import android.content.Intent
import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.kde.kdeconnect.feature.share.domain.model.SharedContent
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class SharedContentParserTest {

    private fun textOf(text: String) = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, text)

    @Test
    fun tellsLinksFromText() {
        assertEquals(SharedContent.Links(listOf("https://kde.org")), textOf("https://kde.org").toSharedContent())
        assertEquals(SharedContent.Text("see https://kde.org"), textOf("see https://kde.org").toSharedContent())
    }

    @Test
    fun aFileIsSentEvenIfItComesWithALink() {
        val uri = Uri.parse("content://files/1")
        val intent = textOf("https://kde.org").putExtra(Intent.EXTRA_STREAM, uri)
        assertEquals(SharedContent.Files(listOf("content://files/1")), intent.toSharedContent())
    }

    @Test
    fun hasNothingToSend() {
        assertNull(textOf("  ").toSharedContent())
        assertNull(Intent(Intent.ACTION_VIEW).putExtra(Intent.EXTRA_TEXT, "x").toSharedContent())
    }
}
