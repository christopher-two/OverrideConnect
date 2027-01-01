/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.presentation

import org.kde.kdeconnect.feature.presenter.domain.model.Presentation

data class PresenterState(
    /** Null until it's read. */
    val presentation: Presentation? = null,
    /** The phone can be used to point at the slides. */
    val canPoint: Boolean = false,
    /** Null while it isn't on show. */
    val timer: TimerState? = null,
    val isZoomVisible: Boolean = false,
)
