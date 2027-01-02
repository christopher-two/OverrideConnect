/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer.components

import android.view.MotionEvent
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.res.stringResource
import org.kde.kdeconnect.core.designsystem.icons.AppIcons
import org.kde.kdeconnect.core.designsystem.previews.KdeThemePreviews
import org.kde.kdeconnect.core.designsystem.theme.KdeTheme
import org.kde.kdeconnect.feature.remoteinput.R

/** Held with one hand, lets a finger of the other one draw. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun DrawButton(
    isEnabled: Boolean,
    onHoldChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = {},
        modifier = modifier
            .alpha(if (isEnabled) 1f else 0.38f)
            .pointerInteropFilter { event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        if (isEnabled) onHoldChange(true)
                        isEnabled
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        onHoldChange(false)
                        true
                    }
                    else -> false
                }
            },
    ) {
        Icon(AppIcons.TouchApp, stringResource(R.string.digitizer_draw_button))
    }
}

@KdeThemePreviews
@Composable
private fun DrawButtonPreview() {
    KdeTheme {
        DrawButton(isEnabled = true, onHoldChange = {})
    }
}
