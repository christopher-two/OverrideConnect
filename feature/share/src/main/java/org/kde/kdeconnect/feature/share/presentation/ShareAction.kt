/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

sealed interface ShareAction {
    data object ScreenStarted : ShareAction
    data object Refresh : ShareAction
    data class ChooseTarget(val deviceId: String) : ShareAction
}
