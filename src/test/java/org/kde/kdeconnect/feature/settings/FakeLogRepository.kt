/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.settings

import org.kde.kdeconnect.feature.settings.domain.repository.LogRepository

class FakeLogRepository : LogRepository {

    val destinations = mutableListOf<String>()

    override fun exportTo(destination: String) {
        destinations += destination
    }
}
