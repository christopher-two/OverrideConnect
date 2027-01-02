/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.lyrics

import kotlin.math.ceil
import kotlinx.coroutines.flow.toList
import org.kde.kdeconnect.feature.media.domain.model.LyricLine

/** Reads the LRC format: `[mm:ss.xx] text`, with one or more stamps per line. */
object LrcParser {
    private val stamp = Regex("""\[(\d{1,3}):([0-5]?\d)(?:[.:](\d{1,3}))?]""")

    fun parse(lrc: String): List<LyricLine> = lrc.lineSequence()
        .flatMap { raw ->
            var rest = raw.trim()
            val times = mutableListOf<Long>()
            while (true) {
                val match = stamp.matchAt(rest, 0) ?: break
                val (minutes, seconds, fraction) = match.destructured
                times += minutes.toLong() * 60_000 + seconds.toLong() * 1_000 + fraction.padEnd(3, '0').toLong()
                rest = rest.substring(match.value.length).trimStart()
            }
            // Lines without a stamp are tags such as [ar:...] or noise
            val text = rest.trim().ifEmpty { LyricLine.BREAK_MARK }
            times.map { LyricLine(it, text) }.asSequence()
        }
        .sortedBy { it.timeMs }
        .toList()

    /** Index of the verse being sung at [positionMs], or -1 before the first one. */
    fun lineAt(lines: List<LyricLine>, positionMs: Long): Int {
        var low = 0
        var high = lines.size - 1
        var found = -1
        while (low <= high) {
            val middle = (low + high) / 2
            if (lines[middle].timeMs <= positionMs) {
                found = middle
                low = middle + 1
            } else {
                high = middle - 1
            }
        }
        return found
    }

    /**
     * How many of the [wordCount] words of verse [index] to paint as sung. LRC only times whole verses,
     * so this is an estimate: an even pace, never slower than a relaxed singer.
     */
    fun sungWords(lines: List<LyricLine>, index: Int, positionMs: Long, wordCount: Int): Int =
        ceil(sungPart(lines, index, positionMs, wordCount) * wordCount).toInt()

    /** How much of verse [index] has been sung, from 0 to 1, with the same estimate. */
    fun sungFraction(lines: List<LyricLine>, index: Int, positionMs: Long): Float {
        val words = lines.getOrNull(index)?.text?.split(' ')?.size ?: return 0f
        return sungPart(lines, index, positionMs, words).toFloat()
    }

    private fun sungPart(lines: List<LyricLine>, index: Int, positionMs: Long, wordCount: Int): Double {
        val start = lines.getOrNull(index)?.timeMs ?: return 0.0
        val end = lines.getOrNull(index + 1)?.timeMs ?: (start + 5_000)
        val span = minOf((end - start) * 0.85, wordCount * 450.0 + 500).coerceAtLeast(1.0)
        return ((positionMs - start) / span).coerceIn(0.0, 1.0)
    }
}
