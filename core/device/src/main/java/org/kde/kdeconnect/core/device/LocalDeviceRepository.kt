/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.device

import kotlinx.coroutines.flow.Flow

/** What the other devices see of this one. */
interface LocalDeviceRepository {

    /** Emits the current name and then every change. */
    fun observeName(): Flow<String>

    fun setName(name: String)

    /** Returns [name] without what can't be part of one, and not longer than allowed. */
    fun cleanName(name: String): String
}
