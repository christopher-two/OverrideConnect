/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.R
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.feature.navigation.adaptive.navigationItems
import org.kde.kdeconnect.feature.navigation.routes.MainTab

/** Side panel with the same destinations as [CompactNavigationBar], for wide windows. */
@Composable
fun SideNavigation(
    currentTab: MainTab,
    onTabClick: (MainTab) -> Unit,
    width: Dp,
) {
    PermanentDrawerSheet(
        modifier = Modifier.width(width),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        // A phone on its side is low, and lower still in split screen
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.padding(
                    start = SpacingTokens.lg,
                    top = SpacingTokens.md,
                    end = SpacingTokens.lg,
                    bottom = SpacingTokens.md,
                ),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
            navigationItems.forEach { item ->
                NavigationDrawerItem(
                    label = { Text(stringResource(item.labelRes)) },
                    selected = item.tab == currentTab,
                    onClick = { onTabClick(item.tab) },
                    icon = { Icon(imageVector = item.icon, contentDescription = null) },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    modifier = Modifier.padding(horizontal = SpacingTokens.sm),
                )
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun SideNavigationPreview() {
    KdeTheme {
        SideNavigation(currentTab = MainTab.Settings, onTabClick = {}, width = 264.dp)
    }
}
