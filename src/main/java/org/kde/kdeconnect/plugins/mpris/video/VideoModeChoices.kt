/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.video

import androidx.compose.runtime.mutableStateMapOf

/** The mode picked by hand for a player, which overrides the guess while the app is running. */
internal object VideoModeChoices {
    val byPlayer = mutableStateMapOf<String, Boolean>()
}
