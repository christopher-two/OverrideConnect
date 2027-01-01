/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** If it isn't visible, its place stays empty. */
@Composable
fun RowScope.RemoteButton(
    icon: ImageVector,
    @StringRes label: Int,
    onClick: () -> Unit,
    isVisible: Boolean = true,
) {
    if (!isVisible) {
        Spacer(Modifier.weight(1f))
        return
    }
    FilledTonalButton(
        onClick = onClick,
        contentPadding = PaddingValues(),
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = stringResource(label),
            modifier = Modifier.size(40.dp),
        )
    }
}
