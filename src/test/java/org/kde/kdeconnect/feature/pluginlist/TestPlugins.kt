/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist

import org.kde.kdeconnect.feature.pluginlist.domain.model.PluginSummary

fun pluginSummary(key: String) = PluginSummary(
    key = key,
    name = key,
    description = "",
    isEnabled = true,
    canOpenSettings = false,
)
