/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.digitizer

import org.kde.kdeconnect.feature.remoteinput.domain.model.PenEvent

sealed interface DigitizerAction {
    data object ScreenStarted : DigitizerAction
    data object ScreenStopped : DigitizerAction
    data class PadResized(val width: Int, val height: Int) : DigitizerAction
    data class Draw(val event: PenEvent) : DigitizerAction
    data object EnterFullscreen : DigitizerAction
    data object ExitFullscreen : DigitizerAction
}
