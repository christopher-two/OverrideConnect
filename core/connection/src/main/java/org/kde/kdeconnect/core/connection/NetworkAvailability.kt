/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection

import kotlinx.coroutines.flow.StateFlow

/** Whether this device is on a network where others can be found, which a cellular one is not. */
interface NetworkAvailability {

    /** True as well while there is no way to know. */
    val isAvailable: StateFlow<Boolean>
}
