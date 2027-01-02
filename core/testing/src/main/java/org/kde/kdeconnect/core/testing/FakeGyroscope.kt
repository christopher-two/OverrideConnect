/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import org.kde.kdeconnect.core.common.sensors.AngularVelocity
import org.kde.kdeconnect.core.common.sensors.Gyroscope

class FakeGyroscope(override val isAvailable: Boolean = true) : Gyroscope {

    val velocities = MutableSharedFlow<AngularVelocity>()

    override fun observe(): Flow<AngularVelocity> = velocities
}
