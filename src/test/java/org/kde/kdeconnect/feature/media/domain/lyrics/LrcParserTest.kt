/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.lyrics

import org.junit.Assert.assertEquals
import org.junit.Test
import org.kde.kdeconnect.feature.media.domain.model.LyricLine

class LrcParserTest {
    private val lines = LrcParser.parse(
        """
        [ar:Someone]
        [00:12.50] second verse
        [00:05.00][01:02.30] chorus
        [00:20.5]
        """.trimIndent()
    )

    @Test
    fun readsStampsInOrderAndSkipsTags() {
        assertEquals(
            listOf(
                LyricLine(5_000, "chorus"),
                LyricLine(12_500, "second verse"),
                LyricLine(20_500, "♪"),
                LyricLine(62_300, "chorus"),
            ),
            lines,
        )
    }

    @Test
    fun findsTheVerseBeingSung() {
        assertEquals(-1, LrcParser.lineAt(lines, 4_999))
        assertEquals(0, LrcParser.lineAt(lines, 5_000))
        assertEquals(1, LrcParser.lineAt(lines, 20_499))
        assertEquals(3, LrcParser.lineAt(lines, 999_000))
    }

    @Test
    fun paintsWordsProgressively() {
        assertEquals(0, LrcParser.sungWords(lines, 0, 5_000, 4))
        assertEquals(2, LrcParser.sungWords(lines, 0, 6_150, 4))
        assertEquals(4, LrcParser.sungWords(lines, 0, 11_000, 4))
    }

    @Test
    fun theSungPartOfAVerseGoesFromNothingToAll() {
        val lines = listOf(LyricLine(1_000, "one two three four"), LyricLine(5_000, "next"))
        assertEquals(0f, LrcParser.sungFraction(lines, 0, 500), 0f)
        assertEquals(0.5f, LrcParser.sungFraction(lines, 0, 2_150), 0.01f)
        assertEquals(1f, LrcParser.sungFraction(lines, 0, 4_900), 0f)
        assertEquals(0f, LrcParser.sungFraction(lines, -1, 4_900), 0f)
    }
}
