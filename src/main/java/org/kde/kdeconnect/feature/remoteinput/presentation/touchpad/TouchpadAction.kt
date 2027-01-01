/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.touchpad

import org.kde.kdeconnect.feature.remoteinput.domain.model.RemoteInput

sealed interface TouchpadAction {
    data object ScreenResumed : TouchpadAction
    data object ScreenPaused : TouchpadAction
    data class Send(val input: RemoteInput) : TouchpadAction

    /** A finger that moves the pointer takes it from the gyroscope. */
    data class SetPointerTaken(val isTaken: Boolean) : TouchpadAction
}
