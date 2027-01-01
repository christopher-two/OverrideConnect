/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation

import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSection

data class PluginListState(
    /** Null until it's read. */
    val deviceName: String? = null,
    val sections: List<PluginSection> = emptyList(),
    /** Null while the user isn't looking at them. */
    val stats: String? = null,
)
