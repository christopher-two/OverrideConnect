/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.settings

import org.kde.kdeconnect.feature.pluginsettings.domain.model.PluginSettings

data class PluginSettingsState(
    /** Null until it's read. */
    val settings: PluginSettings? = null,
    /** Null while the user isn't looking at them. */
    val stats: String? = null,
)
