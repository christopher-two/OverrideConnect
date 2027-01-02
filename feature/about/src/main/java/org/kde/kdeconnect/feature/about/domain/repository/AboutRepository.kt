/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.about.domain.repository

import org.kde.kdeconnect.feature.about.domain.model.AboutInfo

interface AboutRepository {

    fun getAboutInfo(): AboutInfo

    /** The licenses of the app and of what it's made with. */
    fun getLicenses(): List<String>
}
