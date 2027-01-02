/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.domain.model

data class PluginSummary(
    val key: String,
    val name: String,
    val description: String,
    val isEnabled: Boolean,
    /** Its settings are of a device, so it has to be paired and within reach. */
    val canOpenSettings: Boolean,
)
