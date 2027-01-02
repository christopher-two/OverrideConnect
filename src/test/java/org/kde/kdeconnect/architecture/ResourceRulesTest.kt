/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The texts and their translations. */
class ResourceRulesTest {

    private val modules = GradleModule.all.filter { texts(it).isNotEmpty() }

    @Test
    fun `every text is used`() {
        val files = GradleModule.all.flatMap { it.folders("java") + it.folders("res") }.flatMap { it.walk() } +
            File("src/main/AndroidManifest.xml") + File("src/debug/AndroidManifest.xml")
        val code = files.filter { it.extension == "kt" }.joinToString("\n") { it.readText() }
        val xml = files.filter { it.extension == "xml" }.joinToString("\n") { it.readText() }
        val inCode = Regex("""R\.(?:string|plurals|array)\.(\w+)""").findAll(code).map { it.groupValues[1] }.toSet()
        val inXml = Regex("""@(?:string|plurals|array)/([\w.]+)""").findAll(xml).map { it.groupValues[1] }.toSet()
        check { module -> texts(module).keys - inCode - inXml }
    }

    /** Otherwise the one of the module that the app happens to take last would be seen in both. */
    @Test
    fun `a text is only in one module`() {
        val owners = modules.flatMap { module -> texts(module).keys.map { it to module.name } }.groupBy({ it.first }, { it.second })
        check { module -> texts(module).keys.filter { owners.getValue(it).size > 1 } }
    }

    @Test
    fun `only the texts that can be translated are`() = check { module ->
        val translatable = texts(module).filterValues { attributes -> "translatable=\"false\"" !in attributes }.keys
        resources(module).listFiles().orEmpty()
            .filter { it.name.startsWith("values-") }
            .map { File(it, "strings.xml") }.filter(File::exists)
            .flatMap { file -> (entriesOf(file).keys - translatable).map { "${file.parentFile?.name}: $it" } }
    }

    /** A key with underscores and no spaces is one of the preferences, and its translation would lose what they keep. */
    @Test
    fun `the keys of the preferences aren't translated`() = check { module ->
        Regex("""<string name="[^"]+">([a-z]+(?:_[a-z]+)+)</string>""").findAll(textsFile(module).readText())
            .map { it.groupValues[1] }.toList()
    }

    /** @param problemsIn what breaks the rule in the texts of a module */
    private fun check(problemsIn: (GradleModule) -> Collection<String>) {
        assertTrue(modules.size > 1)
        val broken = modules.flatMap { module -> problemsIn(module).map { "${module.name}: $it" } }
        assertEquals("", broken.sorted().joinToString("\n"))
    }

    private fun resources(module: GradleModule) = File(module.path.ifEmpty { "." }, "src/main/res")

    private fun textsFile(module: GradleModule) = File(resources(module), "values/strings.xml")

    private fun texts(module: GradleModule): Map<String, String> =
        textsFile(module).takeIf(File::exists)?.let(::entriesOf).orEmpty()

    /** By name, with their attributes. */
    private fun entriesOf(file: File): Map<String, String> =
        Regex("""<(?:string-array|string|plurals) name="([^"]+)"([^>]*)>""").findAll(file.readText())
            .associate { it.groupValues[1] to it.groupValues[2] }
}
