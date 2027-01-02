/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes

import org.kde.kdeconnect.feature.remoteinput.domain.model.KeystrokeTarget

sealed interface SendKeystrokesAction {
    data object ScreenStarted : SendKeystrokesAction
    data class ChangeText(val text: String) : SendKeystrokesAction
    data class Send(val target: KeystrokeTarget) : SendKeystrokesAction
}
