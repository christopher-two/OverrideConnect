/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.data.repository

import android.content.Context
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect_tp.R

class AboutRepositoryImplTest {

    @Test
    fun splitsTheLicenses() {
        val text = listOf("First\n", "", "\nSecond\nline\n").joinToString("-".repeat(80))
        val context = mockk<Context> {
            every { resources.openRawResource(R.raw.license) } returns text.byteInputStream()
        }
        assertEquals(listOf("First", "Second\nline"), AboutRepositoryImpl(context).getLicenses())
    }
}
