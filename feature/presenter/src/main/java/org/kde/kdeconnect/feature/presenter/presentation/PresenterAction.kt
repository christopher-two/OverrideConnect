/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation

import org.kde.kdeconnect.feature.presenter.domain.model.PresenterKey

sealed interface PresenterAction {
    data class Press(val key: PresenterKey) : PresenterAction

    data object StartPointing : PresenterAction
    data object StopPointing : PresenterAction

    data object ShowZoom : PresenterAction
    data object HideZoom : PresenterAction

    data object ShowTimer : PresenterAction
    data object HideTimer : PresenterAction
    data object ToggleTimer : PresenterAction
    data object ResetTimer : PresenterAction
}
