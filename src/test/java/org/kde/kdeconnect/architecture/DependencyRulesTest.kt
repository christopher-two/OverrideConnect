/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Test

class DependencyRulesTest {

    @Test
    fun `nobody keeps its only instance by itself`() = checkRule(
        mapOf(
            "KdeConnectAccessibilityService.kt" to "Android makes it, and its plugins need the one that is on",
            "plugins/remotekeyboardime/RemoteKeyboardService.kt" to "Android makes it, and its plugins need the one that is on",
        ),
    ) { source -> source.find(Regex("""\bfun getInstance\b|\b(var|val) instance\b""")) }

    @Test
    fun `an object doesn't remember anything, as what does is made by Koin`() = checkRule { source ->
        if (!topLevelObject.containsMatchIn(source.body)) return@checkRule null
        source.find(memory)
    }

    @Test
    fun `only the app knows Koin, and the others get what they need when they are made`() = checkRule { source ->
        val koin = source.imports.filter { it.startsWith("org.koin.") }
        when {
            !source.isIn("app") -> koin
            !source.isIn("app/di") -> koin.filter { it.startsWith("org.koin.dsl.") || it.startsWith("org.koin.core.module.") }
            else -> emptyList()
        }.takeIf { it.isNotEmpty() }?.joinToString()
    }

    @Test
    fun `only the core network knows how the requests are made`() = checkRule { source ->
        val isAllowed = source.isIn("core/network") || source.path == "app/di/core/CoreModule.kt"
        source.imports.filter { !isAllowed && it.startsWith("io.ktor.") || it.startsWith("okhttp3.") }
            .takeIf { it.isNotEmpty() }?.joinToString()
            ?: source.find(Regex("""\b(Https?URLConnection|openConnection\(|openStream\(|DefaultHttpClient)"""))
    }

    private companion object {
        val topLevelObject = Regex("""^(?:\w+ )*object \w+""", RegexOption.MULTILINE)

        /** What belongs to the object itself, not to one of its functions. */
        val memory = Regex(
            """^ {4}(?:@\w+ )?(?:\w+ )*(?:var \w+|val \w+.*\b(?:Mutable\w+|\w*HashMap|LruCache|CopyOnWrite\w+|Atomic\w+)\b.*)""",
            RegexOption.MULTILINE,
        )
    }
}
