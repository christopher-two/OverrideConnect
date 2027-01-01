/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

sealed interface CatalogLookup {
    /** Nothing about films or series belongs on screen. */
    data object Hidden : CatalogLookup

    /** Something could be looked up, and the user has yet to say whether it may. */
    data object Ask : CatalogLookup

    /** Nothing is looked up by itself, the user can say what it is. [site] is what the title says, if only that. */
    data class Identify(val site: String? = null) : CatalogLookup

    data class Found(val info: MediaInfo) : CatalogLookup
}
