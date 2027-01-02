/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

import org.kde.kdeconnect.feature.media.domain.guess.comparableName

/** What is being watched, as its player tells it. */
data class CatalogQuery(val deviceId: String, val playerName: String, val title: String, val url: String) {

    /** What the user picks is for this title in this player. */
    val key: String
        get() = "$deviceId/$playerName/" + comparableName(title).ifEmpty { title }
}
