/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad.components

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
import org.kde.kdeconnect.feature.remoteinput.domain.model.KeyStroke
import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput

/** It's forgotten when it has more text than this, which nobody sees. */
private const val MAX_LENGTH = 2048

/**
 * A text field that nobody sees, for the keyboard to write in. What is written and deleted is sent, and so are the keys
 * of a real keyboard.
 */
@Composable
fun KeyCaptureField(
    onInput: (RemoteInput) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    var value by remember { mutableStateOf(TextFieldValue("")) }
    var sentLength by remember { mutableIntStateOf(0) }
    val onValueChange: (TextFieldValue) -> Unit = { newValue ->
        value = newValue
        // What is still being composed can change
        if (newValue.composition == null) {
            val length = newValue.text.length
            if (length > sentLength) onInput(RemoteInput.TypeText(newValue.text.substring(sentLength)))
            repeat(sentLength - length) { onInput(RemoteInput.TypeKey(KeyStroke(KeyEvent.KEYCODE_DEL))) }
            sentLength = length
            if (length > MAX_LENGTH) {
                value = TextFieldValue("")
                sentLength = 0
            }
        }
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .focusRequester(focusRequester)
            .onPreviewKeyEvent { event ->
                val key = event.nativeKeyEvent
                if (key.keyCode == KeyEvent.KEYCODE_BACK) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyUp) onInput(RemoteInput.TypeKey(key.toKeyStroke()))
                event.type == KeyEventType.KeyUp || event.type == KeyEventType.KeyDown
            },
        singleLine = true,
        cursorBrush = SolidColor(Color.Transparent),
        textStyle = TextStyle(color = Color.Transparent),
    )
}

private fun KeyEvent.toKeyStroke() = KeyStroke(
    keyCode = keyCode,
    unicodeChar = unicodeChar,
    displayLabel = displayLabel.code,
    isAltPressed = isAltPressed,
    isCtrlPressed = isCtrlPressed,
    isShiftPressed = isShiftPressed,
    isMetaPressed = isMetaPressed,
)
