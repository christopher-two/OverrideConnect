/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings

import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository

class FakeNotificationAppRepository(private val names: List<String>) : NotificationAppRepository {

    override var areEnabledByDefault = true
    val disabled = mutableSetOf<String>()
    val privacy = mutableMapOf<String, NotificationPrivacy>()

    override fun getApps(): List<NotificationApp> =
        names.map { NotificationApp(packageName = it, name = it, icon = null, isEnabled = it !in disabled) }

    override fun setEnabled(packageName: String, isEnabled: Boolean) {
        if (isEnabled) disabled -= packageName else disabled += packageName
    }

    override fun getPrivacy(packageName: String): NotificationPrivacy =
        privacy[packageName] ?: NotificationPrivacy(hidesContents = false, hidesImages = false)

    override fun setPrivacy(packageName: String, privacy: NotificationPrivacy) {
        this.privacy[packageName] = privacy
    }
}
