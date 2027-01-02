/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.player.layout

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerFramesTest {
    /** Phones, a small floating window, a tablet held upright and a phone on its side. */
    private val phoneSizes = listOf(390f to 752f, 320f to 500f, 360f to 640f, 800f to 1180f, 800f to 330f)
    private val fontScales = listOf(1f, 1.5f)

    private fun assertStacked(frames: List<Frame>, width: Float, height: Float) {
        frames.zipWithNext().forEach { (upper, lower) ->
            assertTrue("$upper overlaps $lower", upper.bottom <= lower.y + 0.5f)
        }
        frames.forEach {
            assertTrue("$it leaves the screen", it.x >= 0 && it.right <= width + 0.5f && it.bottom <= height + 0.5f)
        }
    }

    @Test
    fun theClosedPlayerStacksWithoutOverlapping() {
        for ((width, height) in phoneSizes) for (scale in fontScales) {
            val f = phoneFrames(width, height, scale, openLyrics = false)
            assertStacked(
                listOf(f.cover, f.title, f.progress, f.transport, f.secondary, f.volume, f.lyrics),
                width,
                f.contentHeight,
            )
        }
    }

    @Test
    fun openingTheLyricsKeepsEverythingOnScreen() {
        for ((width, height) in phoneSizes.filter { it.second >= 500f }) for (scale in fontScales) {
            val f = phoneFrames(width, height, scale, openLyrics = true)
            assertEquals(height, f.contentHeight)
            assertStacked(listOf(f.cover, f.lyrics, f.progress, f.transport), width, height)
            assertTrue(f.cover.right <= f.title.x)
            assertTrue(f.title.bottom <= f.lyrics.y)
        }
    }

    @Test
    fun aWideScreenPutsTheLyricsBesideThePlayer() {
        for ((width, height) in listOf(1280f to 736f, 840f to 480f)) {
            assertTrue(isWidePlayer(width, height))
            val f = wideFrames(width, height, 1f)
            val column = listOf(f.cover, f.title, f.progress, f.transport, f.secondary, f.volume)
            assertStacked(column, width, f.contentHeight)
            assertTrue(column.all { it.right < f.lyrics.x })
            assertTrue(f.lyrics.right <= width)
        }
        assertFalse(isWidePlayer(800f, 1180f))
    }
}
