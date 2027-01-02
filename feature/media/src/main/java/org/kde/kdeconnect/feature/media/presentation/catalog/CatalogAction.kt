/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.presentation.catalog

import org.kde.kdeconnect.feature.media.domain.model.CatalogQuery
import org.kde.kdeconnect.feature.media.domain.model.Film

sealed interface CatalogAction {
    /** @param query null if no video is on */
    data class Watch(val query: CatalogQuery?) : CatalogAction
    data class SetConsent(val isAllowed: Boolean) : CatalogAction
    data object Identify : CatalogAction
    data object StopIdentifying : CatalogAction

    /** Moves a series chosen by hand to another episode of its season. */
    data class MoveToEpisode(val number: Int) : CatalogAction
    data class OpenFilm(val film: Film) : CatalogAction
    data class OpenPageThere(val film: Film) : CatalogAction
}
