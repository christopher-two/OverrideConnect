/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
plugins {
    alias(libs.plugins.kdeconnect.androidLibrary)
    alias(libs.plugins.kdeconnect.testing)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

ksp {
    arg("com.albertvaka.classindexksp.annotations", "org.kde.kdeconnect.core.device.plugin.LoadablePlugin")
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.connection)
    implementation(projects.core.designsystem)
    implementation(projects.core.device)
    implementation(projects.core.protocol)
    implementation(projects.core.security)
    implementation(projects.core.ui)

    // The android-smsmms library is the only way I know to handle MMS in Android
    // (Shouldn't a phone OS make phone things easy?)
    // This library was originally authored as com.klinkerapps at https://github.com/klinker41/android-smsmms.
    // However, that version is under-loved. I have therefore made "some fixes" and published it.
    // Please see https://invent.kde.org/sredman/android-smsmms/-/tree/master
    implementation(libs.android.smsmms)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.documentfile)
    implementation(libs.androidx.media)
    implementation(libs.apache.sshd.core)
    implementation(libs.apache.sshd.scp)
    implementation(libs.apache.sshd.sftp)
    implementation(libs.coil.core)
    implementation(libs.coil.network.okhttp)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.reactive.streams) // For device controls
    implementation(libs.rxjava) // For device controls
    implementation(libs.slf4j.api)
    implementation(libs.slf4j.handroid)

    ksp(libs.classindexksp) // Makes the list of the plugins

    // SSHD finds them by name, see SshdEnvironment
    runtimeOnly(libs.apache.sshd.mina)
    runtimeOnly(libs.apache.mina.core)
}
