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

/**
 * The classes that are written as a text, which nobody notices when they are moved or deleted: the app is built all the
 * same and fails when it runs.
 */
class ClassNamesTest {

    @Test
    fun `the ones in the build exist`() {
        val names = Regex(""""(org[./]kde[./]kdeconnect[./][\w./]+)"""").findAll(buildCode())
            .map { it.groupValues[1].replace('/', '.') }.toList()
        assertTrue(names.isNotEmpty())
        assertExist(names)
    }

    @Test
    fun `the ones in the manifests and the shortcuts exist`() {
        val files = listOf("src/main", "src/debug").flatMap { listOf("$it/AndroidManifest.xml", "$it/res/xml/shortcuts.xml") }
        val names = files.flatMap { file ->
            val text = File(file).readText()
            // An alias isn't a class: it's the old name of one
            val declared = Regex("""<(?:application|activity|service|receiver|provider)\s[^>]*?android:name="([^"]+)"""")
            val called = Regex("""android:(?:targetActivity|parentActivityName|targetClass)="([^"]+)"""")
            listOf(declared, called).flatMap { pattern -> pattern.findAll(text).map { it.groupValues[1] } }
        }.filter { it.startsWith("org.kde.kdeconnect.") }
        assertTrue(names.isNotEmpty())
        assertExist(names)
    }

    /** Without the names of the plugins of `build-logic`, which aren't in the app. */
    private fun buildCode(): String {
        val conventions = File("build-logic/conventions/src").walk().filter { it.extension == "kt" }.map { it.readText() }
        return (GradleModule.all.map { it.build } + conventions).joinToString("\n")
    }

    private fun assertExist(names: List<String>) {
        val missing = names.distinct().filter { name ->
            val path = name.replace('.', '/')
            GradleModule.all.flatMap { it.folders("java") }.none { folder ->
                listOf("$path.kt", "$path.java").any { File(folder, it).exists() }
            }
        }
        assertEquals("", missing.sorted().joinToString("\n"))
    }
}
