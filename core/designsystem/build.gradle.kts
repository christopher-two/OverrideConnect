/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
plugins {
    alias(libs.plugins.kdeconnect.androidLibrary)
    alias(libs.plugins.kdeconnect.compose)
    alias(libs.plugins.kdeconnect.testing)
}

dependencies {
    implementation(projects.core.common)

    implementation(libs.androidx.core.ktx)
    implementation(libs.material.icons.cmp)
    implementation(libs.material.icons.filled)
    implementation(libs.material.kolor)
}
