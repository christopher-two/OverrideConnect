/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.model

import org.kde.kdeconnect.core.picture.Picture

/** An app of this phone whose notifications can be sent. */
data class NotificationApp(
    val packageName: String,
    val name: String,
    val icon: Picture?,
    val isEnabled: Boolean,
)
