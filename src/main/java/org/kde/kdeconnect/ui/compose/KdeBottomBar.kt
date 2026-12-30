/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.ui.AboutDestination
import org.kde.kdeconnect.ui.DeviceDestination
import org.kde.kdeconnect.ui.MainDestination
import org.kde.kdeconnect.ui.OverviewDestination
import org.kde.kdeconnect.ui.SettingsDestination
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

@Composable
fun KdeBottomNavigationBar(
    currentDestination: MainDestination?,
    onOverviewClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    NavigationBar {
        NavigationBarItem(
            selected = currentDestination is OverviewDestination ||
                currentDestination is DeviceDestination,
            onClick = onOverviewClick,
            icon = {
                Icon(
                    imageVector = AppIcons.PhoneAndroid,
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.devices)) },
        )
        NavigationBarItem(
            selected = currentDestination is SettingsDestination,
            onClick = onSettingsClick,
            icon = {
                Icon(
                    imageVector = AppIcons.Settings,
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.settings)) },
        )
        NavigationBarItem(
            selected = currentDestination is AboutDestination,
            onClick = onAboutClick,
            icon = {
                Icon(
                    imageVector = AppIcons.Info,
                    contentDescription = null,
                )
            },
            label = { Text(stringResource(R.string.about)) },
        )
    }
}
