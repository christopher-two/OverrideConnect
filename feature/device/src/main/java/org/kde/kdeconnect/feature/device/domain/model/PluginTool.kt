/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.model

/** Something that a plugin offers to do with the device. [id] tells it from the other tools of the device. */
data class PluginTool(
    val id: String,
    val pluginKey: String,
    val name: String,
)
