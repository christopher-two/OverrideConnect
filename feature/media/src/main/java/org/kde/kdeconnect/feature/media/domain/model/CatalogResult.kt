/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** What a search of the film service finds. */
data class CatalogResult(
    val id: Int,
    val isSeries: Boolean,
    val name: String,
    val originalName: String,
    val year: String?,
    val image: CatalogPicture?,
)
