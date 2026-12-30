/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.plugins.mousepad

import android.view.KeyEvent
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Invisible Compose text field used as the input target for the soft/hardware keyboard.
 * Text committed by the IME is forwarded to the remote host via [KeyEventHelper], and
 * deletions are translated into backspace/forward-delete packets.
 */
@Composable
fun KeyCaptureField(
    deviceId: String,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    var value by remember { mutableStateOf(TextFieldValue("")) }
    var lastCommittedLength by remember { mutableIntStateOf(0) }

    BasicTextField(
        value = value,
        onValueChange = { newValue ->
            val newText = newValue.text
            if (newValue.composition == null) {
                if (newText.length > lastCommittedLength) {
                    val appended = newText.substring(lastCommittedLength)
                    if (appended.isNotEmpty()) {
                        KeyEventHelper.sendChars(deviceId, appended)
                    }
                    lastCommittedLength = newText.length
                } else if (newText.length < lastCommittedLength) {
                    repeat(lastCommittedLength - newText.length) {
                        KeyEventHelper.sendSpecialKey(deviceId, KeyEvent.KEYCODE_DEL)
                    }
                    lastCommittedLength = newText.length
                }
            }
            value = newValue
            // Keep the internal buffer bounded; this only happens after a large amount of text.
            if (value.text.length > 2048 && value.composition == null) {
                value = TextFieldValue("")
                lastCommittedLength = 0
            }
        },
        modifier = modifier
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                val native = event.nativeKeyEvent
                when (event.type) {
                    KeyEventType.KeyDown -> KeyEventHelper.shouldConsumeKeyDown(native.keyCode)

                    KeyEventType.KeyUp -> {
                        if (native.keyCode == KeyEvent.KEYCODE_BACK) {
                            false
                        } else {
                            KeyEventHelper.handleKeyUp(deviceId, native.keyCode, native)
                            true
                        }
                    }

                    else -> false
                }
            },
        singleLine = true,
        cursorBrush = SolidColor(Color.Transparent),
        textStyle = TextStyle(color = Color.Transparent),
    )
}
