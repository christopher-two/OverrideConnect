/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.bigscreen.speech

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** @param isAvailable whether the phone can understand what is said */
@Stable
class SpeechInput(
    val isAvailable: Boolean,
    private val isAllowed: () -> Boolean,
    private val onListen: () -> Unit,
    private val onAskPermission: () -> Unit,
) {
    var isPermissionExplained by mutableStateOf(false)
        private set

    fun start() {
        if (isAllowed()) onListen() else isPermissionExplained = true
    }

    fun askPermission() {
        isPermissionExplained = false
        onAskPermission()
    }

    fun dismissExplanation() {
        isPermissionExplained = false
    }
}
