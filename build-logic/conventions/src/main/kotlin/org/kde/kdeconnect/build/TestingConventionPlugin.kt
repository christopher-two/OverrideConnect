/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.build

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.ExternalModuleDependency
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/** A module with tests, which share their fakes in `:core:testing`. */
class TestingConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        dependencies {
            add("testImplementation", project(":core:testing"))
            add("testImplementation", libs.library("junit"))
            add("testImplementation", libs.library("kotlinx-coroutines-test"))
            add("testImplementation", libs.library("mockk"))
            add("testImplementation", libs.library("androidx-junit"))
            // Tests can't use the logs of Android
            add("testImplementation", libs.library("slf4j-simple"))
            addProvider<_, ExternalModuleDependency>("testImplementation", libs.library("robolectric")) {
                exclude(mapOf("group" to "org.robolectric", "module" to "nativeruntime-dist-compat"))
            }
        }
        tasks.withType<Test>().configureEach {
            testLogging.exceptionFormat = TestExceptionFormat.FULL
        }
    }
}
