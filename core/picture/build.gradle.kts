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

    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.core.ktx)
    implementation(libs.coil.core)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.material.kolor)
}
