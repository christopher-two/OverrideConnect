/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.picture

/** Finds the color that stands for a picture, for a theme to grow from it. Remembers the last ones. */
interface SeedColorFinder {

    /** The color already found for the picture with this [key], as ARGB. */
    fun peek(key: String): Int?

    /** Null if the picture has no color to speak of. */
    suspend fun find(key: String, picture: Picture): Int?
}
