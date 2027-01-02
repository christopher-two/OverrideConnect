/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
plugins {
    alias(libs.plugins.kdeconnect.androidLibrary)
    alias(libs.plugins.kdeconnect.testing)
}

dependencies {
    implementation(projects.core.common)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.ktor.client.core)

    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.ktor.client.okhttp)
}
