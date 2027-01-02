/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.presentation.composetext

sealed interface ComposeTextEvent {
    /** The device is gone or can't be controlled. */
    data object Close : ComposeTextEvent
    data object DeviceNotReachable : ComposeTextEvent
}
