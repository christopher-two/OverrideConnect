/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.presentation.notifications

import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy

sealed interface NotificationAppsAction {
    data class Search(val query: String) : NotificationAppsAction
    data class SetAllEnabled(val areEnabled: Boolean) : NotificationAppsAction
    data class SetEnabled(val app: NotificationApp, val isEnabled: Boolean) : NotificationAppsAction
    data class OpenOptions(val app: NotificationApp) : NotificationAppsAction
    data object OpenPrivacy : NotificationAppsAction
    data class ChangePrivacy(val privacy: NotificationPrivacy) : NotificationAppsAction
    data object CloseOptions : NotificationAppsAction
}
