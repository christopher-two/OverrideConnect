/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** The texts and their translations. */
class ResourceRulesTest {

    private val resources = File("src/main/res")
    private val texts = entriesOf(File(resources, "values/strings.xml"))

    @Test
    fun `every text is used`() {
        val sources = listOf("src/main", "src/debug").flatMap { File(it).walk() }
        val code = sources.filter { it.extension == "kt" }.joinToString("\n") { it.readText() }
        val xml = sources.filter { it.extension == "xml" }.joinToString("\n") { it.readText() }
        val inCode = Regex("""\bR\.(?:string|plurals|array)\.(\w+)""").findAll(code).map { it.groupValues[1] }.toSet()
        val inXml = Regex("""@(?:string|plurals|array)/([\w.]+)""").findAll(xml).map { it.groupValues[1] }.toSet()
        assertEquals("", (texts.keys - inCode - inXml).sorted().joinToString("\n"))
    }

    @Test
    fun `only the texts that can be translated are`() {
        val translatable = texts.filterValues { attributes -> "translatable=\"false\"" !in attributes }.keys
        val extra = resources.listFiles().orEmpty()
            .filter { it.name.startsWith("values-") }
            .map { File(it, "strings.xml") }.filter(File::exists)
            .flatMap { file -> (entriesOf(file).keys - translatable).map { "${file.parentFile?.name}: $it" } }
        assertEquals("", extra.sorted().joinToString("\n"))
    }

    /** A key with underscores and no spaces is one of the preferences, and its translation would lose what they keep. */
    @Test
    fun `the keys of the preferences aren't translated`() {
        val text = File(resources, "values/strings.xml").readText()
        val keys = Regex("""<string name="[^"]+">([a-z]+(?:_[a-z]+)+)</string>""").findAll(text).map { it.groupValues[1] }
        assertEquals("", keys.joinToString("\n"))
    }

    /** By name, with their attributes. */
    private fun entriesOf(file: File): Map<String, String> =
        Regex("""<(?:string-array|string|plurals) name="([^"]+)"([^>]*)>""").findAll(file.readText())
            .associate { it.groupValues[1] to it.groupValues[2] }
}
