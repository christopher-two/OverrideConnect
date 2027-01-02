/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.build

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

/** What the app and its modules are compiled with. Kotlin takes the version of Java from here. */
internal fun Project.configureAndroid(android: CommonExtension) {
    val javaVersion = JavaVersion.toVersion(libs.version("java"))
    android.compileSdk {
        version = release(libs.version("compileSdk")) { minorApiLevel = libs.version("compileSdkMinor") }
    }
    android.defaultConfig.minSdk = libs.version("minSdk") // https://apilevels.com/
    android.compileOptions.sourceCompatibility = javaVersion
    android.compileOptions.targetCompatibility = javaVersion
    // Support for the new language APIs in old versions of Android
    android.compileOptions.isCoreLibraryDesugaringEnabled = true
    android.lint.abortOnError = false
    android.lint.checkReleaseBuilds = false

    dependencies {
        // It has a bug that causes a crash when using PosixFilePermission and minSdk < 26, as SSHD Core does.
        // See FixPosixFilePermissionClassVisitorFactory.
        add("coreLibraryDesugaring", libs.library("android-desugarJdkLibsNio"))
    }
}
