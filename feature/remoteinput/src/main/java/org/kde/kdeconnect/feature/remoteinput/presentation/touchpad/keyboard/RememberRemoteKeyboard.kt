/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.keyboard

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import kotlinx.coroutines.flow.first
import org.kde.kdeconnect.feature.remoteinput.R

/** @param showsAtFirst null while it isn't known */
@Composable
fun rememberRemoteKeyboard(showsAtFirst: Boolean?, isSupported: Boolean): RemoteKeyboard {
    val context = LocalContext.current
    val density = LocalDensity.current
    val windowInfo = LocalWindowInfo.current
    val controller = LocalSoftwareKeyboardController.current
    val insets = WindowInsets.ime
    val currentIsSupported by rememberUpdatedState(isSupported)
    val keyboard = remember(context, density, controller, insets) {
        RemoteKeyboard(
            focusRequester = FocusRequester(),
            isShown = { insets.getBottom(density) > 0 },
            isSupported = { currentIsSupported },
            onUnsupported = {
                Toast.makeText(context, R.string.mousepad_keyboard_input_not_supported, Toast.LENGTH_SHORT).show()
            },
            controller = controller,
        )
    }
    LaunchedEffect(keyboard, showsAtFirst) {
        when (showsAtFirst) {
            true -> {
                // Android ignores it until the window has the focus
                snapshotFlow { windowInfo.isWindowFocused }.first { it }
                keyboard.show()
            }
            false -> keyboard.hide()
            null -> Unit
        }
    }
    return keyboard
}
