/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.data.repository

import android.content.Context
import androidx.annotation.RawRes
import org.kde.kdeconnect.feature.about.domain.model.AboutInfo
import org.kde.kdeconnect.feature.about.domain.repository.AboutRepository

/**
 * @param usesFilmCatalog whether the app has a key to ask about films
 * @param licensesRes the texts of the licenses of what the app is made of, one after the other
 */
class AboutRepositoryImpl(
    private val context: Context,
    private val versionName: String,
    private val usesFilmCatalog: Boolean,
    @param:RawRes private val licensesRes: Int,
) : AboutRepository {

    override fun getAboutInfo() = AboutInfo(
        versionName = versionName,
        bugReportUrl = "$REPOSITORY_URL/issues",
        sourceCodeUrl = REPOSITORY_URL,
        mainDevelopers = MAIN_DEVELOPERS,
        authors = AUTHORS,
        usesFilmCatalog = usesFilmCatalog,
    )

    override fun getLicenses(): List<String> = context.resources.openRawResource(licensesRes)
        .bufferedReader()
        .use { it.readText() }
        .split(LICENSE_SEPARATOR)
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    private companion object {
        const val REPOSITORY_URL = "https://github.com/christopher-two/OverrideConnect"
        val LICENSE_SEPARATOR = "-".repeat(80)
    }
}
