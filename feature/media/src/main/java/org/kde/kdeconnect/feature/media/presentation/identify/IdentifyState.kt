/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.identify

import org.kde.kdeconnect.feature.media.domain.model.CatalogResult
import org.kde.kdeconnect.feature.media.domain.model.Episode
import org.kde.kdeconnect.feature.media.domain.model.MediaPick
import org.kde.kdeconnect.feature.media.domain.model.Season
import org.kde.kdeconnect.feature.media.domain.model.Show

data class IdentifyState(
    val name: String = "",
    val site: String? = null,
    /** Null until it's read or the user answers. */
    val isAllowed: Boolean? = null,
    val results: List<CatalogResult> = emptyList(),
    /** What the results are for. */
    val searchedName: String? = null,
    val hasFailed: Boolean = false,
    val chosen: CatalogResult? = null,
    /** The chosen series, once it's read. */
    val show: Show? = null,
    val season: Int = 0,
    val episodes: List<Episode> = emptyList(),
    val episode: Int = 0,
) {
    /** The chosen one stays alone once its episodes are listed, to leave them room. */
    val visibleResults: List<CatalogResult>
        get() = if (show != null) listOfNotNull(chosen) else results

    val hasNoResults: Boolean
        get() = results.isEmpty() && searchedName == name && name.isNotBlank()

    /** The specials are left out. */
    val seasons: List<Season>
        get() = show?.seasons.orEmpty().filter { it.number > 0 }

    val pick: MediaPick?
        get() = chosen?.let { chosen ->
            when {
                !chosen.isSeries -> MediaPick(isSeries = false, chosen.id)
                episodes.any { it.number == episode } -> MediaPick(isSeries = true, chosen.id, season, episode)
                else -> null
            }
        }
}
