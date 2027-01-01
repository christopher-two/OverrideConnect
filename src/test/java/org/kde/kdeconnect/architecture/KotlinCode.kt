/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

/** Takes out of Kotlin code what isn't code, keeping its lines, so that the rules don't trip over a comment. */
internal object KotlinCode {

    private val charLiteral = Regex("""'(\\u[0-9a-fA-F]{4}|\\.|[^'\\])'""")

    fun strip(text: String): String {
        val code = StringBuilder(text.length)
        var index = 0
        while (index < text.length) {
            val end = when {
                text.startsWith("//", index) -> text.indexOf('\n', index).orEnd(text)
                text.startsWith("/*", index) -> endOfComment(text, index)
                text.startsWith(RAW_QUOTE, index) -> endOfRawString(text, index)
                text[index] == '"' -> endOfString(text, index)
                else -> charLiteral.matchAt(text, index)?.range?.let { it.last + 1 } ?: index
            }
            if (end == index) {
                code.append(text[index++])
            } else {
                if (text[index] == '"') code.append(EMPTY_STRING)
                repeat(text.substring(index, end).count { it == '\n' }) { code.append('\n') }
                index = end
            }
        }
        return code.toString()
    }

    /** Kotlin lets comments be one inside another. */
    private fun endOfComment(text: String, start: Int): Int {
        var depth = 0
        var index = start
        while (index < text.length) {
            when {
                text.startsWith("/*", index) -> { depth++; index += 2 }
                text.startsWith("*/", index) -> { depth--; index += 2 }
                else -> index++
            }
            if (depth == 0) return index
        }
        return text.length
    }

    private fun endOfRawString(text: String, start: Int): Int {
        val close = text.indexOf(RAW_QUOTE, start + RAW_QUOTE.length)
        if (close < 0) return text.length
        var end = close + RAW_QUOTE.length
        while (end < text.length && text[end] == '"') end++ // The string may end in quotes of its own
        return end
    }

    private fun endOfString(text: String, start: Int): Int {
        var index = start + 1
        while (index < text.length) {
            when {
                text[index] == '\\' -> index += 2
                text.startsWith("\${", index) -> index = endOfTemplate(text, index + 2)
                text[index] == '"' -> return index + 1
                else -> index++
            }
        }
        return text.length
    }

    private fun endOfTemplate(text: String, start: Int): Int {
        var depth = 1
        var index = start
        while (index < text.length) {
            when (text[index]) {
                '"' -> { index = endOfString(text, index); continue }
                '{' -> depth++
                '}' -> if (--depth == 0) return index + 1
            }
            index++
        }
        return text.length
    }

    private fun Int.orEnd(text: String): Int = if (this < 0) text.length else this

    private const val RAW_QUOTE = "\"\"\""
    private const val EMPTY_STRING = "\"\""
}
