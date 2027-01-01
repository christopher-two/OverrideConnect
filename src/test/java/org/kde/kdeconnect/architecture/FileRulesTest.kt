/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Test

/** What each file has, and how it's written. */
class FileRulesTest {

    @Test
    fun `a file has one type and is called like it`() = checkRule(
        mapOf(
            "feature/media/presentation/lyrics/components/LyricsPeek.kt" to "PeekLine is private to the component",
        ),
    ) { source ->
        val types = source.topLevelTypes
        types.joinToString().takeIf { types.size > 1 || types.size == 1 && types.single() != source.name }
    }

    @Test
    fun `a type isn't hidden inside another`() = checkRule { source ->
        // The cases of a sealed type are part of it, and what is private serves only the one that has it
        if (Regex("""\bsealed (class|interface)\b""").containsMatchIn(source.body)) return@checkRule null
        nestedType.findAll(source.body)
            .filterNot { "private" in it.value || "companion" in it.value }
            .map { it.groupValues[1] }.toList().takeIf { it.isNotEmpty() }?.joinToString()
    }

    @Test
    fun `a name says what the file is for`() = checkRule { source ->
        source.name.takeIf { Regex("""(Utils?|Helpers?|Manager|Common|Misc|Extensions)$|^Data$""").containsMatchIn(it) }
    }

    @Test
    fun `everything is imported by its name`() = checkRule { source ->
        source.imports.filter { it.endsWith("*") }.takeIf { it.isNotEmpty() }?.joinToString()
            ?: source.find(Regex("""(?<![\w.])(?:java|javax|android|androidx|kotlin|kotlinx|org|com|io)(?:\.[a-z]\w*)+\.[A-Za-z]\w+"""))
    }

    @Test
    fun `nothing is left to do`() = checkRule { source ->
        "TODO or FIXME".takeIf { source.has(Regex("""\b(TODO|FIXME)\b""")) }
    }

    @Test
    fun `failures go to the log`() = checkRule { source -> source.find(Regex("""printStackTrace|System\.(out|err)|\bprintln\(""")) }

    @Test
    fun `every file says its license`() = checkRule { source ->
        "no SPDX-License-Identifier".takeUnless { source.has(Regex("SPDX-License-Identifier: ")) }
    }

    private companion object {
        val nestedType = Regex(
            """^[ \t]+(?:\w+ )*(?:class|interface|object) (\w+)(?=[^\n]*)""",
            RegexOption.MULTILINE,
        )
    }
}
