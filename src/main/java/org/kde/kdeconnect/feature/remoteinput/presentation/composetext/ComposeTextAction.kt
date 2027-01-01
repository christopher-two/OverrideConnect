/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.composetext

sealed interface ComposeTextAction {
    data class ChangeText(val text: String) : ComposeTextAction
    data object Clear : ComposeTextAction
    data object Send : ComposeTextAction
    data object ScreenStopped : ComposeTextAction
}
