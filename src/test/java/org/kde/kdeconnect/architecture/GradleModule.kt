/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import java.io.File

/** One of the modules of the project, such as `core/common`. The app is the one of the root, whose path is empty. */
internal class GradleModule(val path: String) {

    private val folder = File(path.ifEmpty { "." })

    val name: String = path.ifEmpty { "app" }

    /** The package that all its files are in, as folders. */
    val packagePath: String = "org/kde/kdeconnect/$name"

    val build: String = File(folder, "build.gradle.kts").readText()

    /** The modules that its code depends on. Those of its tests don't count. */
    val dependencies: List<String> = dependency.findAll(build).map { it.groupValues[1].replace('.', '/') }.toList()

    /** The folder of [kind], such as `java` or `res`, of what it's made of and of what is only in its debug version. */
    fun folders(kind: String): List<File> =
        listOf("main", "debug").map { File(folder, "src/$it/$kind") }.filter(File::exists)

    companion object {
        private val included = Regex("""^include\(":([\w:]+)"\)$""", RegexOption.MULTILINE)
        private val dependency = Regex("""^ {4}(?:api|implementation)\(projects\.([\w.]+)\)""", RegexOption.MULTILINE)

        val app = GradleModule("")

        val all: List<GradleModule> = listOf(app) + included.findAll(File("settings.gradle.kts").readText())
            .map { GradleModule(it.groupValues[1].replace(':', '/')) }
    }
}
