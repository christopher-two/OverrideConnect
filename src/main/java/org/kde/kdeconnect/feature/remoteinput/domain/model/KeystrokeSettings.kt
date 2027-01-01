/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.feature.remoteinput.domain.model

/** What other apps may do with the keyboard of the devices. */
data class KeystrokeSettings(
    val isEnabled: Boolean,
    /** What is harmless is sent without asking, if there is only one device to send it to. */
    val sendsSafeTextAtOnce: Boolean,
)
