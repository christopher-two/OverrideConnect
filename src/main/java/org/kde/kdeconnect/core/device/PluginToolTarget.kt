/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

/** What happens when the user chooses a tool of a plugin. */
sealed interface PluginToolTarget {

    data class Screen(val screen: ToolScreen) : PluginToolTarget

    /** Something that is done at once, without leaving the screen. */
    class Action(val run: () -> Unit) : PluginToolTarget
}
