/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
plugins {
    alias(libs.plugins.kdeconnect.androidLibrary)
    alias(libs.plugins.kdeconnect.testing)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    implementation(projects.core.common)

    implementation(libs.kotlinx.serialization.json)

    testImplementation(projects.core.device)
}
