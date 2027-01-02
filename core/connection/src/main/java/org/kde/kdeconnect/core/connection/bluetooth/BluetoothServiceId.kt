/*
 * SPDX-FileCopyrightText: 2016 Saikrishna Arcot <saiarcot895@gmail.com>
 * SPDX-FileCopyrightText: 2024 Rob Emery <git@mintsoft.net>
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.connection.bluetooth

import java.lang.Long as JavaLong
import java.util.UUID

/** How the service of the app is found among those of a Bluetooth device. */
internal object BluetoothServiceId {
    val uuid: UUID = UUID.fromString("185f3df4-3268-4e3f-9fca-d4d5059915bd")

    // Some versions of Android tell the ids of the other device the other way round
    private val reversedUuid = UUID(
        JavaLong.reverseBytes(uuid.leastSignificantBits),
        JavaLong.reverseBytes(uuid.mostSignificantBits),
    )

    fun matches(otherUuid: String): Boolean = otherUuid == uuid.toString() || otherUuid == reversedUuid.toString()
}
