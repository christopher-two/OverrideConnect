/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import java.io.File

/** A file of the app. Its [path] starts at the package of the app: `core/device/Device.kt`. */
internal class KotlinSource(val path: String, private val text: String) {

    private val code: String = KotlinCode.strip(text)

    val name: String = path.substringAfterLast('/').removeSuffix(".kt")

    val packages: List<String> = path.split('/').dropLast(1)

    val imports: List<String> = importLine.findAll(code).map { it.groupValues[1] }.toList()

    /** The code without its imports, comments and texts. */
    val body: String = importLine.replace(packageLine.replace(code, ""), "")

    /** The layer of the feature it belongs to, if any. */
    val layer: String? = packages.firstOrNull { it in LAYERS }

    /** What it imports of the app, without the package of the app: `core.device.Device`. */
    val ownImports: List<String> = imports.filter { it.startsWith(APP_PACKAGE) }.map { it.removePrefix(APP_PACKAGE) }

    val topLevelTypes: List<String> = topLevelType.findAll(body).map { it.groupValues[1] }.toList()

    fun isIn(vararg folders: String): Boolean = folders.any { path.startsWith("$it/") }

    fun has(words: Regex): Boolean = words.containsMatchIn(text)

    /** What [pattern] finds in the code, or null if it finds nothing. */
    fun find(pattern: Regex): String? =
        pattern.findAll(body).map { it.value.trim() }.distinct().toList().takeIf { it.isNotEmpty() }?.joinToString()

    companion object {
        val LAYERS = setOf("domain", "data", "presentation", "di")
        private const val APP_PACKAGE = "org.kde.kdeconnect."
        private val importLine = Regex("""^import ([\w.*]+)(?: as \w+)?[ \t]*$""", RegexOption.MULTILINE)
        private val packageLine = Regex("""^package .*$""", RegexOption.MULTILINE)
        private val topLevelType = Regex(
            """^(?:@\w+(?:\([^)]*\))?\s+)*(?:(?:\w+) )*(?:class|interface|object) (\w+)""",
            RegexOption.MULTILINE,
        )

        private const val ROOT = "org/kde/kdeconnect"

        /** What the app is made of, without what only its tests use. */
        val all: List<KotlinSource> = GradleModule.all.filter { it.name != "core/testing" }.flatMap(::of)

        fun of(module: GradleModule): List<KotlinSource> = module.folders("java").flatMap { folder ->
            val root = File(folder, ROOT)
            root.walk().filter { it.extension == "kt" }.map { file ->
                KotlinSource(file.relativeTo(root).invariantSeparatorsPath, file.readText())
            }
        }
    }
}
