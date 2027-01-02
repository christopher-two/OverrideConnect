/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.designsystem.components.preferences

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import org.kde.kdeconnect.core.designsystem.components.KdeRowAction
import org.kde.kdeconnect.core.designsystem.components.KdeRowIcon
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens

/**
 * A row in a [KdeGroup]. [icon] renders a [KdeRowIcon] tile at the start. A navigable row ([onClick] set
 * and no [trailing]) gets a [KdeRowAction] circle at the end showing [actionIcon].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PreferenceRow(
    title: String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    icon: ImageVector? = null,
    actionIcon: ImageVector = AppIcons.ChevronRight,
) {
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    }
    val summaryColor = if (enabled) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
    }
    val shapes = ListItemDefaults.shapes(shape = ShapeTokens.compact)
    val colors = ListItemDefaults.segmentedColors(
        containerColor = MaterialTheme.colorScheme.surfaceBright,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceBright,
    )
    val headline: @Composable () -> Unit = {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = contentColor,
        )
    }
    val supporting: (@Composable () -> Unit)? = if (!summary.isNullOrEmpty()) {
        {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = summaryColor,
            )
        }
    } else {
        null
    }

    val leading: (@Composable () -> Unit)? = icon?.let { imageVector ->
        {
            KdeRowIcon(icon = imageVector)
        }
    }
    val action: (@Composable () -> Unit)? = if (onClick != null && trailing == null) {
        {
            KdeRowAction(icon = actionIcon, contentDescription = null)
        }
    } else {
        trailing
    }

    if (onClick != null) {
        SegmentedListItem(
            onClick = onClick,
            shapes = shapes,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            verticalAlignment = Alignment.CenterVertically,
            colors = colors,
            leadingContent = leading,
            supportingContent = supporting,
            trailingContent = action,
            content = headline,
        )
    } else {
        SegmentedListItem(
            shapes = shapes,
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            verticalAlignment = Alignment.CenterVertically,
            colors = colors,
            leadingContent = leading,
            supportingContent = supporting,
            trailingContent = action,
            content = headline,
        )
    }
}
