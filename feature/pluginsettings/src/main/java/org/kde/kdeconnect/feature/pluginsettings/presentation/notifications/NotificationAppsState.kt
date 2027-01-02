/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications

import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy

data class NotificationAppsState(
    /** Null until they're read. */
    val apps: List<NotificationApp>? = null,
    val areEnabledByDefault: Boolean = true,
    val query: String = "",
    /** The app whose options are open. */
    val openApp: NotificationApp? = null,
    /** What is left out of the notifications of [openApp], or null while the user isn't choosing it. */
    val openPrivacy: NotificationPrivacy? = null,
) {
    /** Those that match what is being looked for. */
    val shownApps: List<NotificationApp> = apps.orEmpty().filter { it.name.contains(query.trim(), ignoreCase = true) }
}
