/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
plugins {
    alias(libs.plugins.kdeconnect.androidLibrary)
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.connection)
    implementation(projects.core.device)
    implementation(projects.core.network)
    implementation(projects.core.picture)
    implementation(projects.core.protocol)
    implementation(projects.core.security)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.test)
    implementation(libs.mockk)
}
