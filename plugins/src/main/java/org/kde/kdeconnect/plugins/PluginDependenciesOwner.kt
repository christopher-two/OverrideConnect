/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins

import android.content.Context

/** The application has to be one. */
interface PluginDependenciesOwner {
    val pluginDependencies: PluginDependencies
}

internal val Context.pluginDependencies: PluginDependencies
    get() = (applicationContext as PluginDependenciesOwner).pluginDependencies
