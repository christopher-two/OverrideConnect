/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.feature.remoteinput.R
import org.kde.kdeconnect.feature.remoteinput.domain.model.MouseButton

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MouseButtons(onClick: (MouseButton) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        SideMouseButton(
            label = stringResource(R.string.mousepad_button_left),
            description = stringResource(R.string.left_click),
            shapes = ButtonDefaults.shapes(
                shape = ButtonGroupDefaults.connectedLeadingButtonShape,
                pressedShape = ButtonGroupDefaults.connectedLeadingButtonPressShape,
            ),
            onClick = { onClick(MouseButton.Left) },
        )
        FilledTonalButton(
            onClick = { onClick(MouseButton.Middle) },
            shapes = ButtonDefaults.shapes(
                shape = ShapeDefaults.Small,
                pressedShape = ButtonGroupDefaults.connectedMiddleButtonPressShape,
            ),
            contentPadding = PaddingValues(),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Icon(
                imageVector = AppIcons.MoreVert,
                contentDescription = stringResource(R.string.middle_click),
                modifier = Modifier.size(24.dp),
            )
        }
        SideMouseButton(
            label = stringResource(R.string.mousepad_button_right),
            description = stringResource(R.string.right_click),
            shapes = ButtonDefaults.shapes(
                shape = ButtonGroupDefaults.connectedTrailingButtonShape,
                pressedShape = ButtonGroupDefaults.connectedTrailingButtonPressShape,
            ),
            onClick = { onClick(MouseButton.Right) },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RowScope.SideMouseButton(
    label: String,
    description: String,
    shapes: ButtonShapes,
    onClick: () -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        shapes = shapes,
        contentPadding = PaddingValues(),
        modifier = Modifier
            .weight(3f)
            .fillMaxHeight()
            .semantics { contentDescription = description },
    ) {
        Text(text = label, style = MaterialTheme.typography.titleMedium)
    }
}

@KdeThemePreviews
@Composable
private fun MouseButtonsPreview() {
    KdeTheme {
        MouseButtons(onClick = {})
    }
}
