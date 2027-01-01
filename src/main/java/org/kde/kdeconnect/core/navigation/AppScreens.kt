/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.navigation

import android.content.Intent
import org.kde.kdeconnect.core.device.ToolScreen

/** The screens that can be opened from a notification, a tile or a shortcut, without knowing who shows them. */
interface AppScreens {

    /** The app as it was left. */
    fun app(): Intent

    fun devices(): Intent

    /** @param deviceId null if it's no longer known, which opens the app as it was left */
    fun device(deviceId: String?): Intent

    /** Over the device, so that going back leads to it. */
    fun tool(deviceId: String, screen: ToolScreen, playerName: String? = null): Intent

    /** Over the device, so that going back leads to it. */
    fun pluginSettings(deviceId: String, pluginKey: String): Intent

    /** The one from which the phone rings, until whoever finds it stops it. */
    fun ringing(deviceId: String): Intent
}
