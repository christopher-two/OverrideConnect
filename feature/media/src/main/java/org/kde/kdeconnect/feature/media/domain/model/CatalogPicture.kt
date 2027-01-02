/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.media.domain.model

/** A picture of the film service, which has them in several sizes. */
data class CatalogPicture(private val baseUrl: String, private val path: String) {

    /** @param width one of those that the service has: 154, 185, 300, 342 or 780 */
    fun url(width: Int): String = "$baseUrl/w$width$path"
}
