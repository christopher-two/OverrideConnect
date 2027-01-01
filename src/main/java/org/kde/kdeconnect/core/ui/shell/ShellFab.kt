/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens

/** The main action of a screen that isn't at the root of a tab. */
@Composable
fun ShellFab(fab: ScreenFab) {
    ExtendedFloatingActionButton(
        onClick = fab.onClick,
        text = { Text(fab.label) },
        icon = { Icon(fab.icon, contentDescription = null) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = ShapeTokens.standard,
        modifier = Modifier.height(68.dp),
    )
}

@KdeThemePreviews
@Composable
private fun ShellFabPreview() {
    KdeTheme {
        ShellFab(ScreenFab(label = "Add command", icon = AppIcons.Add, onClick = {}))
    }
}
