/*
 * SPDX-FileCopyrightText: 2026 KDE Connect contributors
 *
 * SPDX-License-Identifier: GPL-2.0-only OR GPL-3.0-only OR LicenseRef-KDE-Accepted-GPL
 */
package org.kde.kdeconnect.core.testing

import org.kde.kdeconnect.core.connection.DeviceConnections

class FakeDeviceConnections : DeviceConnections {

    var refreshCount = 0
        private set

    override fun refresh() {
        refreshCount++
    }
}
