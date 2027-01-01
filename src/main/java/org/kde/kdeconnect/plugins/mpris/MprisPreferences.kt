/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris

import org.kde.kdeconnect_tp.BuildConfig

/** Choices about the player that are for the whole app, not for a device. */
object MprisPreferences {

    /** Off until the user turns it on: looking lyrics up tells an outside service what is being listened to. */
    const val LYRICS_ENABLED = "mpris_lyrics_enabled"

    /** Not there until the user answers: looking films up tells an outside service what is being watched. */
    const val CATALOG_ENABLED = "mpris_catalog_enabled"

    /** Without a key of its own, the app can't ask the service about films. */
    val isCatalogAvailable: Boolean
        get() = BuildConfig.TMDB_API_KEY.isNotEmpty()
}
