/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Test

/** Who may know whom. See docs/decisions/0001-arquitectura-por-paquetes-y-koin.md. */
class LayerRulesTest {

    @Test
    fun `every file is in one of the four parts of the app`() = checkRule(
        mapOf(
            "KdeConnectAccessibilityService.kt" to "Android keeps by this name that the user turned it on",
        ),
    ) { source -> "not in $PARTS".takeUnless { source.packages.firstOrNull() in PARTS } }

    @Test
    fun `the core knows nobody else`() = checkRule { source ->
        source.takeIf { it.isIn("core") }?.importsOf("app", "feature", "plugins")
    }

    @Test
    fun `the plugins only know the core`() = checkRule { source ->
        source.takeIf { it.isIn("plugins") }?.importsOf("app", "feature")
    }

    @Test
    fun `a feature doesn't know the app nor other features, except for the navigation`() = checkRule { source ->
        if (!source.isIn("feature")) return@checkRule null
        val feature = source.packages[1]
        source.ownImports.filter {
            val (part, name) = it.split('.')
            part == "app" || part == "feature" && name != feature && name != "navigation"
        }.takeIf { it.isNotEmpty() }?.joinToString()
    }

    @Test
    fun `the domain doesn't know Android nor the other layers`() = checkRule { source ->
        if (source.layer != "domain") return@checkRule null
        source.importsOf("plugins") ?: source.importsOfLayers("data", "presentation", "di")
            ?: source.imports.filter { it.startsWithAny("android.", "androidx.", "org.koin.", "io.ktor.", "coil3.") }
                .takeIf { it.isNotEmpty() }?.joinToString()
    }

    @Test
    fun `the presentation doesn't know where the data comes from`() = checkRule { source ->
        source.takeIf { it.layer == "presentation" }?.run { importsOf("plugins") ?: importsOfLayers("data", "di") }
    }

    @Test
    fun `the data doesn't know who shows it`() = checkRule { source ->
        source.takeIf { it.layer == "data" }?.importsOfLayers("presentation", "di")
    }

    @Test
    fun `a ViewModel only depends on use cases`() = checkRule(
        mapOf(
            "feature/media/presentation/identify/IdentifyViewModel.kt" to "IdentifyStart is what it was opened with",
            "feature/presenter/presentation/PresenterViewModel.kt" to "TimeSource is the clock of Kotlin, given to test it",
        ),
    ) { source ->
        val parameters = viewModelParameters.find(source.body)?.groupValues?.get(1) ?: return@checkRule null
        // What the screen was opened with
        val values = plainValues + source.ownImports.filter { ".domain.model." in it }.map { it.substringAfterLast('.') }
        parameterType.findAll(parameters).map { it.groupValues[1] }
            .filterNot { it.endsWith("UseCase") || it in values }
            .toList().takeIf { it.isNotEmpty() }?.joinToString()
    }

    @Test
    fun `only the navigation touches the back stacks`() = checkRule { source ->
        if (source.isIn("feature/navigation")) return@checkRule null
        source.find(Regex("""\b(\w*[bB]ackStack\w*|NavDisplay)\b"""))
    }

    private fun KotlinSource.importsOf(vararg parts: String): String? =
        ownImports.filter { it.substringBefore('.') in parts }.takeIf { it.isNotEmpty() }?.joinToString()

    private fun KotlinSource.importsOfLayers(vararg layers: String): String? =
        ownImports.filter { it.startsWith("feature.") || it.startsWith("app.") }
            .filter { import -> import.split('.').firstOrNull { it in KotlinSource.LAYERS } in layers }
            .takeIf { it.isNotEmpty() }?.joinToString()

    private fun String.startsWithAny(vararg prefixes: String): Boolean = prefixes.any(::startsWith)

    private companion object {
        val PARTS = setOf("app", "core", "feature", "plugins")
        val viewModelParameters = Regex("""class \w+ViewModel\(([^)]*)\)""")
        val parameterType = Regex(""":\s*(\w+)""")
        val plainValues = setOf("String", "Int", "Boolean", "Long", "SavedStateHandle")
    }
}
