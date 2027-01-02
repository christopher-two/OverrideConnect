/*
 * SPDX-FileCopyrightText: 2023 Dmitry Yudin <dgyudin@gmail.com>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */

package org.kde.kdeconnect.core.designsystem.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import org.kde.kdeconnect.core.designsystem.R
import org.kde.kdeconnect.core.designsystem.icons.AppIcons

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KdeTopAppBar(
    title: String = stringResource(R.string.app_name),
    subTitle: String? = null,
    navIcon: ImageVector = AppIcons.ArrowBack,
    navIconDescription: String = "",
    navIconOnClick: (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit) = {},
) {
    val titleContent: @Composable () -> Unit = {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            // Commented for now because the MDC and androidx toolbars don't set this either
            // https://github.com/material-components/material-components-android/issues/4073
            // https://github.com/androidx/androidx/blob/androidx-main/appcompat/appcompat/src/main/res/layout/abc_action_bar_title_item.xml
            // modifier = Modifier.semantics { heading() }
        )
    }
    val navigationContent: @Composable () -> Unit = {
        if (navIconOnClick != null) {
            KdeTopBarIconButton(icon = navIcon, contentDescription = navIconDescription, onClick = navIconOnClick)
        }
    }
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
        scrolledContainerColor = MaterialTheme.colorScheme.background,
    )

    // Single-row bar: the title (and optional subtitle) share one row, no large two-level header.
    if (subTitle != null) {
        TopAppBar(
            title = titleContent,
            subtitle = {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            navigationIcon = navigationContent,
            actions = actions,
            colors = colors,
        )
    } else {
        TopAppBar(
            title = titleContent,
            navigationIcon = navigationContent,
            actions = actions,
            colors = colors,
        )
    }
}
