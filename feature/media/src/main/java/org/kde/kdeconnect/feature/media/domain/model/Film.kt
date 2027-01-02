/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

data class Film(
    val id: Int,
    val name: String,
    val year: String?,
    val minutes: Int?,
    val genre: String?,
    val rating: Double?,
    val overview: String,
    val image: CatalogPicture?,
    val backdrop: CatalogPicture?,
) {
    /** The page of the service about it. */
    val pageUrl: String
        get() = "https://www.themoviedb.org/movie/$id"
}
