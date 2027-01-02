/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.common.sensors

import kotlinx.coroutines.flow.Flow

interface Gyroscope {

    val isAvailable: Boolean

    /** The sensor is only on while this is collected. Empty if there is none. */
    fun observe(): Flow<AngularVelocity>
}
