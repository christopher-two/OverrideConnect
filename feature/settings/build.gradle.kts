/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
plugins {
    alias(libs.plugins.kdeconnect.feature)
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.connection)
    implementation(projects.core.designsystem)
    implementation(projects.core.device)
    implementation(projects.core.ui)
    implementation(projects.feature.navigation)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.savedstate)
    implementation(libs.androidx.navigation3.runtime)

    testImplementation(libs.material.kolor)
}
