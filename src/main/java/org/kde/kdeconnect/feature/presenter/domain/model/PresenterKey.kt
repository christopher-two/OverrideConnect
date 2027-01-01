/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.presenter.domain.model

import com.composables.icons.materialicons.filled.Fullscreen

/** What the computer that shows the slides can be told to do. */
enum class PresenterKey {
    NextSlide,
    PreviousSlide,
    Fullscreen,
    Exit,
    ZoomIn,
    ZoomOut,
}
