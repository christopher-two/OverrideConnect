/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.domain.repository

import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy

interface NotificationAppRepository {

    /** Whether the apps send their notifications unless they're turned off. */
    var areEnabledByDefault: Boolean

    /** The apps that can show notifications, sorted by name. It takes a while. */
    fun getApps(): List<NotificationApp>

    fun setEnabled(packageName: String, isEnabled: Boolean)

    fun getPrivacy(packageName: String): NotificationPrivacy

    fun setPrivacy(packageName: String, privacy: NotificationPrivacy)
}
