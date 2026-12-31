/*
 * SPDX-FileCopyrightText: 2026 Override
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mpris.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ShapeDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

class ConnectedAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

/** Icon buttons joined as one connected group, a pill split between them. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedIconButtons(actions: List<ConnectedAction>, buttonSize: DpSize, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
        actions.forEachIndexed { index, action ->
            val shapes = when {
                // A button on its own stays round
                actions.size == 1 -> IconButtonDefaults.shapes()
                index == 0 -> IconButtonDefaults.shapes(
                    shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                    pressedShape = ButtonGroupDefaults.connectedLeadingButtonPressShape,
                )

                index == actions.lastIndex -> IconButtonDefaults.shapes(
                    shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                    pressedShape = ButtonGroupDefaults.connectedTrailingButtonPressShape,
                )

                else -> IconButtonDefaults.shapes(
                    shape = ShapeDefaults.Small,
                    pressedShape = ButtonGroupDefaults.connectedMiddleButtonPressShape,
                )
            }
            FilledTonalIconButton(
                onClick = action.onClick,
                shapes = shapes,
                modifier = Modifier.size(
                    width = if (actions.size == 1) buttonSize.height else buttonSize.width,
                    height = buttonSize.height,
                ),
            ) {
                Icon(action.icon, action.label, Modifier.size(22.dp))
            }
        }
    }
}
