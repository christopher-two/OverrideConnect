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
    api(projects.core.connection)
    api(projects.core.protocol)

    implementation(projects.core.common)
    implementation(projects.core.network)
    implementation(projects.core.security)

    implementation(libs.androidx.core.ktx)
    implementation(libs.bcpkix.jdk18on)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.univocity.parsers)

    testImplementation(libs.ktor.client.core)
    testImplementation(libs.ktor.client.mock)
}
