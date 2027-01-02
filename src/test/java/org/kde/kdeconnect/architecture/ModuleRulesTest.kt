/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.architecture

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

/** What each Gradle module has, and who may depend on whom. See docs/decisions/0002-modulos-de-gradle.md. */
class ModuleRulesTest {

    @Test
    fun `every module is in the build`() {
        val folders = listOf("core", "feature", "plugins").flatMap { File(it).walk().maxDepth(1) }
            .filter { File(it, "build.gradle.kts").exists() }
            .map { it.invariantSeparatorsPath }
        assertEquals(folders.sorted(), GradleModule.all.map { it.path }.filter(String::isNotEmpty).sorted())
    }

    @Test
    fun `a module only has its own package`() = checkModules { module ->
        KotlinSource.of(module).map { it.path }
            .filterNot { "org/kde/kdeconnect/$it".startsWith(module.packagePath + "/") || it in misplaced }
    }

    @Test
    fun `the core only depends on the core`() = checkModules { module ->
        module.dependencies.filter { module.name.startsWith("core/") && !it.startsWith("core/") }
    }

    @Test
    fun `the plugins only depend on the core`() = checkModules { module ->
        module.dependencies.filter { module.name == "plugins" && !it.startsWith("core/") }
    }

    @Test
    fun `a feature doesn't depend on another, except for the navigation`() = checkModules { module ->
        module.dependencies.filter {
            module.name.startsWith("feature/") && it.startsWith("feature/") && it != "feature/navigation"
        }
    }

    @Test
    fun `the app connects all the modules`() = assertEquals(
        GradleModule.all.map { it.name }.filterNot { it == "app" || it == "core/testing" }.sorted(),
        GradleModule.app.dependencies.sorted(),
    )

    @Test
    fun `only the app has Koin`() = checkModules { module ->
        Regex("""libs\.koin\.[\w.]+""").findAll(module.build).map { it.value }.toList().takeIf { module.name != "app" }.orEmpty()
    }

    @Test
    fun `what the modules are compiled with is in build-logic`() = checkModules { module ->
        Regex("""\b(compileSdk|minSdk|targetSdk|compileOptions|jvmTarget)\b""").findAll(module.build).map { it.value }.toList()
    }

    @Test
    fun `a library has its version in the catalog`() = checkModules { module ->
        Regex("""(?:mplementation|api|runtimeOnly|ksp)\("[^"]*"\)""").findAll(module.build).map { it.value }.toList()
    }

    /** @param problemsIn what breaks the rule in a module */
    private fun checkModules(problemsIn: (GradleModule) -> List<String>) {
        val broken = GradleModule.all.flatMap { module -> problemsIn(module).map { "${module.name}: $it" } }
        assertEquals("", broken.sorted().joinToString("\n"))
    }

    private companion object {
        /** Android keeps by this name that the user turned it on. */
        val misplaced = setOf("KdeConnectAccessibilityService.kt")
    }
}
