/*
 * SPDX-FileCopyrightText: 2014 Albert Vaca Cintora <albertvaka@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device.plugin

import org.kde.kdeconnect.core.device.PluginToolTarget

data class PluginUiMenuEntry(val name: String, val target: PluginToolTarget)
