/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.build

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** A feature with its screens: what all of them draw with, and how their ViewModels work. */
class FeatureConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        pluginManager.apply(AndroidLibraryConventionPlugin::class.java)
        pluginManager.apply(ComposeConventionPlugin::class.java)
        pluginManager.apply(TestingConventionPlugin::class.java)

        dependencies {
            add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
            add("implementation", libs.library("androidx-lifecycle-viewmodel-ktx"))
            add("implementation", libs.library("kotlinx-coroutines-core"))
        }
    }
}
