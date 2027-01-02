/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.device.domain.model

/** A plugin that can't work, or not completely, until the user grants a permission. */
data class RestrictedPlugin(
    val key: String,
    val name: String,
    /** The plugin works without the permission, but does less. */
    val isOptional: Boolean,
)
