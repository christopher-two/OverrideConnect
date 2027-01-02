/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.domain.model

data class AboutInfo(
    val versionName: String,
    val bugReportUrl: String,
    val sourceCodeUrl: String,
    /** Who makes this version of the app. */
    val mainDevelopers: List<Contributor>,
    /** Who made the app that it comes from. */
    val authors: List<Contributor>,
    /** The film service asks to be named, with its logo, where the app is described. */
    val usesFilmCatalog: Boolean,
)
