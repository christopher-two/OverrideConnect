/*
 * SPDX-FileCopyrightText: 2018 Philip Cohn-Cort <cliabhach@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui

/**
 * Theme preference keys and values. The actual Compose theme is applied by
 * [org.kde.kdeconnect.ui.compose.KdeTheme], which observes the stored preference.
 */
object ThemeUtil {
    const val KEY_APP_THEME: String = "theme_pref"
    @Suppress("MemberVisibilityCanBePrivate")
    const val LIGHT_MODE: String = "light"
    @Suppress("MemberVisibilityCanBePrivate")
    const val DARK_MODE: String = "dark"
    const val DEFAULT_MODE: String = "default"
    const val BLACK_MODE: String = "black"
}
