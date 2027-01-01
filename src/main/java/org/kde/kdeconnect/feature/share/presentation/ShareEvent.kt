/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.share.presentation

import org.kde.kdeconnect.feature.share.domain.model.ShareResult

sealed interface ShareEvent {
    data class Finished(val result: ShareResult) : ShareEvent
}
