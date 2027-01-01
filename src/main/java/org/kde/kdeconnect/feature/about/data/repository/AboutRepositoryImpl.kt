/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.data.repository

import android.content.Context
import org.kde.kdeconnect.feature.about.domain.model.AboutInfo
import org.kde.kdeconnect.feature.about.domain.repository.AboutRepository
import org.kde.kdeconnect.plugins.mpris.MprisPreferences
import org.kde.kdeconnect_tp.BuildConfig
import org.kde.kdeconnect_tp.R

class AboutRepositoryImpl(private val context: Context) : AboutRepository {

    override fun getAboutInfo() = AboutInfo(
        versionName = BuildConfig.VERSION_NAME,
        bugReportUrl = "$REPOSITORY_URL/issues",
        sourceCodeUrl = REPOSITORY_URL,
        mainDevelopers = MAIN_DEVELOPERS,
        authors = AUTHORS,
        usesFilmCatalog = MprisPreferences.isCatalogAvailable,
    )

    override fun getLicenses(): List<String> = context.resources.openRawResource(R.raw.license)
        .bufferedReader()
        .use { it.readText() }
        .split(LICENSE_SEPARATOR)
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    private companion object {
        const val REPOSITORY_URL = "https://github.com/christopher-two/kdeconnect-android-expressive"
        val LICENSE_SEPARATOR = "-".repeat(80)
    }
}
