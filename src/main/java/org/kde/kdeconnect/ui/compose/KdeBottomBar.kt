/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.ui.compose

import androidx.compose.ui.layout.Layout
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.foundation.shape.CircleShape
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
import org.kde.kdeconnect.ui.AboutDestination
import org.kde.kdeconnect.ui.DeviceDestination
import org.kde.kdeconnect.ui.MainDestination
import org.kde.kdeconnect.ui.OverviewDestination
import org.kde.kdeconnect.ui.SettingsDestination
import org.kde.kdeconnect_tp.R
import org.kde.kdeconnect.ui.compose.icons.AppIcons

/**
 * Floating, centred toolbar with the three top-level destinations. It is drawn by the app overlay
 * on top of the content (it does not reserve a bottom strip). The selected destination is a
 * filled pill showing icon and label; the others show only their icon. The label is the content
 * description of every item, so screen readers always get it.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KdeBottomNavigationBar(
    currentDestination: MainDestination?,
    onOverviewClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
) {
    HorizontalFloatingToolbar(
        expanded = true,
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            // Distinct from the cards it floats over, plus a shadow.
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        ),
        expandedShadowElevation = 6.dp,
    ) {
        KdeBottomBarItem(
            selected = currentDestination is OverviewDestination ||
                currentDestination is DeviceDestination,
            onClick = onOverviewClick,
            icon = AppIcons.PhoneAndroid,
            label = stringResource(R.string.devices),
        )
        KdeBottomBarItem(
            selected = currentDestination is SettingsDestination,
            onClick = onSettingsClick,
            icon = AppIcons.Settings,
            label = stringResource(R.string.settings),
        )
        KdeBottomBarItem(
            selected = currentDestination is AboutDestination,
            onClick = onAboutClick,
            icon = AppIcons.Info,
            label = stringResource(R.string.about),
        )
    }
}

/**
 * Places the navigation toolbar and the FAB menu next to each other, centred as a group. The menu
 * is wider than its button when open and grows towards the start, so it is positioned by its end.
 */
@Composable
fun KdeFloatingNavigationLayout(
    toolbar: @Composable () -> Unit,
    fabMenu: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(
        contents = listOf(toolbar, fabMenu),
        modifier = modifier.fillMaxWidth(),
    ) { (toolbarMeasurables, fabMeasurables), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val bar = toolbarMeasurables.firstOrNull()?.measure(loose)
        val menu = fabMeasurables.firstOrNull()?.measure(loose)

        val barWidth = bar?.width ?: 0
        val barBottom = NavigationBottomPadding.roundToPx()
        val menuPadding = FabMenuPadding.roundToPx()
        val gap = NavigationGap.roundToPx()
        val buttonWidth = if (menu != null) FabSize.roundToPx() else 0
        val groupWidth = barWidth + if (menu != null) gap + buttonWidth else 0

        val width = constraints.maxWidth
        val height = maxOf((bar?.height ?: 0) + barBottom, menu?.height ?: 0)
        val start = ((width - groupWidth) / 2).coerceAtLeast(0)

        layout(width, height) {
            bar?.placeRelative(start, height - barBottom - bar.height)
            menu?.let {
                // The menu keeps its own padding around the button.
                val end = (start + groupWidth + menuPadding).coerceAtMost(width)
                it.placeRelative(end - it.width, height - it.height)
            }
        }
    }
}

/** Centres the toolbar (64dp) on the medium FAB (80dp plus the menu's 16dp bottom padding). */
private val NavigationBottomPadding = 24.dp
private val NavigationGap = 8.dp
private val FabSize = 80.dp
private val FabMenuPadding = 16.dp

/**
 * One destination. A single composable serves both states so that a selection change animates:
 * the container and content colours cross-fade, and the label expands or collapses.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun KdeBottomBarItem(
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
        label = "KdeBottomBarItemContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = motion.defaultEffectsSpec(),
        label = "KdeBottomBarItemContent",
    )

    Surface(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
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
