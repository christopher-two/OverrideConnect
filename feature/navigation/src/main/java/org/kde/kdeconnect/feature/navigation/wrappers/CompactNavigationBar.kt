/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.navigation.wrappers

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.core.designsystem.theme.ShapeTokens
import org.kde.kdeconnect.feature.navigation.adaptive.navigationItems
import org.kde.kdeconnect.feature.navigation.routes.MainTab

/**
 * Floating, centred toolbar with the main destinations. It is drawn on top of the content (it does
 * not reserve a bottom strip). The selected destination is a filled pill showing icon and label; the
 * others show only their icon. The label is the content description of every item, so screen readers
 * always get it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CompactNavigationBar(
    currentTab: MainTab,
    onTabClick: (MainTab) -> Unit,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            // Distinct from the cards it floats over, plus a shadow.
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
        expandedShadowElevation = 6.dp,
    ) {
        navigationItems.forEach { item ->
            CompactNavigationBarItem(
                selected = item.tab == currentTab,
                onClick = { onTabClick(item.tab) },
                icon = item.icon,
                label = stringResource(item.labelRes),
            )
        }
    }
}

/**
 * One destination. A single composable serves both states so that a selection change animates:
 * the container and content colours cross-fade, and the label expands or collapses.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CompactNavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    label: String,
) {
    val motion = MaterialTheme.motionScheme
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0f)
        },
        animationSpec = motion.defaultEffectsSpec(),
        label = "CompactNavigationBarItemContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = motion.defaultEffectsSpec(),
        label = "CompactNavigationBarItemContent",
    )

    Surface(
        selected = selected,
        onClick = onClick,
        shape = ShapeTokens.pill,
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier
            .height(48.dp)
            .semantics { contentDescription = label },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            AnimatedVisibility(
                visible = selected,
                enter = expandHorizontally(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkHorizontally(motion.defaultSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = label)
                }
            }
        }
    }
}

@KdeThemePreviews
@Composable
private fun CompactNavigationBarPreview() {
    KdeTheme {
        CompactNavigationBar(currentTab = MainTab.Devices, onTabClick = {})
    }
}
