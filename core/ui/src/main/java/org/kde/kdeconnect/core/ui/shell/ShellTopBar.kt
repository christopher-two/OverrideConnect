/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.ui.shell

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.components.KdeMenuItem
import org.kde.kdeconnect.core.designsystem.components.KdeOverflowMenu
import org.kde.kdeconnect.core.designsystem.components.KdeTopAppBar
import org.kde.kdeconnect.core.designsystem.components.KdeTopBarIconButton
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.SpacingTokens
import org.kde.kdeconnect.core.ui.R

/** Top bar of a shell. Without [onBack] there is no back button. */
@Composable
fun ShellTopBar(
    chrome: ScreenChrome,
    onBack: (() -> Unit)?,
) {
    KdeTopAppBar(
        title = chrome.title.orEmpty(),
        subTitle = chrome.subtitle,
        navIconDescription = stringResource(R.string.navigate_up),
        navIconOnClick = onBack,
        actions = {
            val (barActions, menuActions) = chrome.actions.partition { it.icon != null || it.isAlwaysShown }
            barActions.forEach { ShellTopBarAction(it) }
            if (menuActions.isNotEmpty()) {
                KdeOverflowMenu(items = menuActions.map { KdeMenuItem(it.label, onClick = it.onClick) })
            }
        },
    )
}

@Composable
private fun ShellTopBarAction(action: ScreenAction) {
    if (action.icon != null) {
        KdeTopBarIconButton(icon = action.icon, contentDescription = action.label, onClick = action.onClick)
    } else {
        FilledTonalButton(
            onClick = action.onClick,
            modifier = Modifier.padding(horizontal = SpacingTokens.sm),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceBright,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Text(action.label)
        }
    }
}

@KdeThemePreviews
@Composable
private fun ShellTopBarPreview() {
    KdeTheme {
        ShellTopBar(
            chrome = ScreenChrome(
                title = "Plugins",
                subtitle = "Laptop",
                actions = listOf(
                    ScreenAction(label = "Search", icon = AppIcons.Search, onClick = {}),
                    ScreenAction(label = "Statistics", onClick = {}),
                ),
            ),
            onBack = {},
        )
    }
}
