/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about

import org.kde.kdeconnect.feature.about.domain.model.AboutInfo
import org.kde.kdeconnect.feature.about.domain.repository.AboutRepository

class FakeAboutRepository(private val licenses: List<String> = emptyList()) : AboutRepository {

    override fun getAboutInfo() = AboutInfo(
        versionName = "1.0",
        bugReportUrl = "bugs",
        sourceCodeUrl = "source",
        mainDevelopers = emptyList(),
        authors = emptyList(),
        usesFilmCatalog = false,
    )

    override fun getLicenses(): List<String> = licenses
}
