/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog

import org.kde.kdeconnect.feature.media.domain.model.CatalogLookup
import org.kde.kdeconnect.feature.media.domain.model.MediaInfo
import org.kde.kdeconnect.feature.media.presentation.identify.IdentifyStart

data class CatalogState(
    val lookup: CatalogLookup = CatalogLookup.Hidden,
    /** The color that stands for its poster, as ARGB. */
    val color: Int? = null,
    /** The one whose sheet is open. */
    val openFilm: RecommendedFilm? = null,
    /** Set while the user says what is playing. */
    val identifying: IdentifyStart? = null,
) {
    val info: MediaInfo?
        get() = (lookup as? CatalogLookup.Found)?.info
}
