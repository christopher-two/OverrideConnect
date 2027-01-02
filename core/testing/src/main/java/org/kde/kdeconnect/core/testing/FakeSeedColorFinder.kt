/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import org.kde.kdeconnect.core.picture.Picture
import org.kde.kdeconnect.core.picture.SeedColorFinder

/** Every picture has the color of its key. */
class FakeSeedColorFinder(private val colors: Map<String, Int> = emptyMap()) : SeedColorFinder {

    private val found = mutableSetOf<String>()

    override fun peek(key: String): Int? = colors[key].takeIf { key in found }

    override suspend fun find(key: String, picture: Picture): Int? {
        found += key
        return colors[key]
    }
}
