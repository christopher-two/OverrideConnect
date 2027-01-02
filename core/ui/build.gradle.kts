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
    implementation(projects.core.designsystem)
    implementation(projects.core.picture)
    implementation(projects.core.protocol)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
}
