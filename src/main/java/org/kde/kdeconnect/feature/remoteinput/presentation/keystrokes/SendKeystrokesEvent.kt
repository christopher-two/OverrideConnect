/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.keystrokes

sealed interface SendKeystrokesEvent {
    data object NotAllowed : SendKeystrokesEvent
    data class Sent(val text: String, val deviceName: String) : SendKeystrokesEvent
}
