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

class AboutRepositoryImplTest {

    @Test
    fun splitsTheLicenses() {
        val text = listOf("First\n", "", "\nSecond\nline\n").joinToString("-".repeat(80))
        val context = mockk<Context> {
            every { resources.openRawResource(LICENSES_RES) } returns text.byteInputStream()
        }
        val repository = AboutRepositoryImpl(context, "1", usesFilmCatalog = false, licensesRes = LICENSES_RES)
        assertEquals(listOf("First", "Second\nline"), repository.getLicenses())
    }

    private companion object {
        const val LICENSES_RES = 1
    }
}
