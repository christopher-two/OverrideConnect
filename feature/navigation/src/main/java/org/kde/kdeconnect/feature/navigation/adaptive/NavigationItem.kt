/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.adaptive

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.ui.R as UiR
import org.kde.kdeconnect.feature.navigation.R
import org.kde.kdeconnect.feature.navigation.routes.MainTab

/** How a main destination looks, in the floating bar and in the side panel alike. */
data class NavigationItem(
    val tab: MainTab,
    val icon: ImageVector,
    @param:StringRes val labelRes: Int,
)

val navigationItems: List<NavigationItem> = listOf(
    NavigationItem(MainTab.Devices, AppIcons.PhoneAndroid, UiR.string.devices),
    NavigationItem(MainTab.Settings, AppIcons.Settings, R.string.settings),
    NavigationItem(MainTab.About, AppIcons.Info, R.string.about),
)
