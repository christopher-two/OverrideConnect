/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.pluginlist.presentation

sealed interface PluginListAction {
    data class SetPluginEnabled(val pluginKey: String, val isEnabled: Boolean) : PluginListAction
    data object ShowStats : PluginListAction
    data object HideStats : PluginListAction
}
