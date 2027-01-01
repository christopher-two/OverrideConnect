/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginsettings.data.repository

import android.content.Context
import org.kde.kdeconnect.feature.pluginsettings.data.apps.InstalledApps
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationApp
import org.kde.kdeconnect.feature.pluginsettings.domain.model.NotificationPrivacy
import org.kde.kdeconnect.feature.pluginsettings.domain.repository.NotificationAppRepository
import org.kde.kdeconnect.plugins.notifications.AppDatabase
import org.kde.kdeconnect.plugins.notifications.PrivacyOption

internal class NotificationAppRepositoryImpl(
    private val context: Context,
    private val installedApps: InstalledApps,
    private val database: AppDatabase,
) : NotificationAppRepository {

    override var areEnabledByDefault: Boolean
        get() = database.allEnabled
        set(value) {
            database.allEnabled = value
        }

    override fun getApps(): List<NotificationApp> = installedApps.findNotifying()
        .map { app ->
            NotificationApp(
                packageName = app.packageName,
                name = app.loadLabel(context.packageManager).toString(),
                icon = installedApps.iconOf(app),
                isEnabled = database.isEnabled(app.packageName),
            )
        }
        .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER, NotificationApp::name))

    override fun setEnabled(packageName: String, isEnabled: Boolean) = database.setEnabled(packageName, isEnabled)

    override fun getPrivacy(packageName: String): NotificationPrivacy = NotificationPrivacy(
        hidesContents = database.getPrivacy(packageName, PrivacyOption.BLOCK_CONTENTS),
        hidesImages = database.getPrivacy(packageName, PrivacyOption.BLOCK_IMAGES),
    )

    override fun setPrivacy(packageName: String, privacy: NotificationPrivacy) {
        database.setPrivacy(packageName, PrivacyOption.BLOCK_CONTENTS, privacy.hidesContents)
        database.setPrivacy(packageName, PrivacyOption.BLOCK_IMAGES, privacy.hidesImages)
    }
}
