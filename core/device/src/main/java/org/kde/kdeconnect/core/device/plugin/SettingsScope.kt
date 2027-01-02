/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.plugin

import android.content.SharedPreferences

enum class SettingsScope {
    /** Settings are stored in the app-wide default SharedPreferences, shared with other plugins */
    @Deprecated("Use PER_PLUGIN or PER_DEVICE for new plugins")
    APP_WIDE,
    /** Settings are stored in a SharedPreferences file specific to this plugin */
    PER_PLUGIN,
    /** Settings are stored in a SharedPreferences file specific to this plugin and device */
    PER_DEVICE,
}
