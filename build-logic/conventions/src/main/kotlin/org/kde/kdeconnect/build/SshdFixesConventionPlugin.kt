/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.build

import com.android.build.api.instrumentation.InstrumentationScope
import com.android.build.api.variant.ApplicationAndroidComponentsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** Changes what SSHD calls and old versions of Android don't have. Only the app has all the classes to do it. */
class SshdFixesConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.extensions.configure<ApplicationAndroidComponentsExtension> {
            onVariants { variant ->
                variant.instrumentation.transformClassesWith(
                    FixPosixFilePermissionClassVisitorFactory::class.java,
                    InstrumentationScope.ALL,
                ) { }
                variant.instrumentation.transformClassesWith(
                    FixCollectionsClassVisitorFactory::class.java,
                    InstrumentationScope.ALL,
                ) { }
            }
        }
    }
}
